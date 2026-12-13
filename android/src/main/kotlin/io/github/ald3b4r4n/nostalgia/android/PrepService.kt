package io.github.ald3b4r4n.nostalgia.android

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import io.github.ald3b4r4n.nostalgia.core.DiscImage
import io.github.ald3b4r4n.nostalgia.core.Format
import io.github.ald3b4r4n.nostalgia.core.GameLayout
import java.io.File
import java.io.IOException
import java.util.zip.ZipInputStream
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Ponte com libnostalgia_prep.so (android/src/main/cpp/prep.cpp). */
object Prep {
    init {
        System.loadLibrary("nostalgia_prep")
    }

    @JvmStatic external fun runPython(home: String, script: String, args: Array<String>): Int
}

/**
 * Prepara os dados do jogo no próprio celular, num processo separado (":prep"):
 * 1. extrai a imagem do CD escolhida pelo usuário (sem copiá-la antes);
 * 2. instala o Python embutido e os scripts de preparo;
 * 3. executa o preparo do OpenAoK (CAB, regras, textos, mapas de terreno...);
 * 4. apaga do CD copiado o que o motor não usa.
 * O progresso vai para um arquivo de estado que o app acompanha ([GameFiles.readStatus]).
 */
class PrepService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground()
        val uri = intent?.data
        thread(name = "prep") {
            val files = GameFiles(this)
            val code = try {
                run(files, uri)
                files.writeStatus(GameFiles.Status.DONE, 1f, "Pronto", "")
                0
            } catch (e: Throwable) {
                files.writeStatus(GameFiles.Status.FAILED, 0f, e.message ?: e.javaClass.simpleName, files.log.takeIf { it.isFile }?.readText().orEmpty().takeLast(4000))
                1
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            // O Python só inicializa uma vez por processo: o processo termina com o preparo.
            exitProcess(code)
        }
        return START_NOT_STICKY
    }

    private fun run(files: GameFiles, uri: Uri?) {
        val game = files.gameDir
        val cd = File(game, GameLayout.CD_DIR)
        files.log.delete()
        files.markerFile.delete()

        if (uri != null) {
            files.writeStatus(GameFiles.Status.RUNNING, null, "Lendo o CD", "Abrindo a imagem…")
            game.listFiles()?.forEach { if (it.name != "build") it.deleteRecursively() }
            extractDisc(files, uri, cd)
        }
        val missing = GameLayout.missing(cd)
        if (missing.isNotEmpty()) {
            throw IOException("Este disco não parece ser o Age of Empires II: The Age of Kings (faltam ${missing.joinToString()}).")
        }

        files.writeStatus(GameFiles.Status.RUNNING, 0.42f, "Preparando o jogo", "Instalando as ferramentas de preparo…")
        installPython(files)
        copyAssets("prep/tools/data", File(game, "tools/data"))
        copyAssets("prep/fonts", File(game, "fonts"))

        // Acompanha o log do Python para mostrar o progresso.
        val steps = listOf("unpacking", "reading", "extract_tables", "extract_language", "extract_rules", "extract_terrain",
            "extract_interface", "extract_animation", "extract_slp", "extract_annexes", "generate_annex", "extract_building",
            "extract_blendmasks", "extract_ai", "extract_techtree", "extract_hotkeys", "extract_connections", "Game data ready")
        val labels = mapOf(
            "unpacking" to "Descompactando o EMPIRES2.CAB", "reading" to "Lendo as regras do jogo (EMPIRES2.DAT)",
            "extract_language" to "Textos do jogo", "extract_terrain" to "Terrenos", "extract_interface" to "Interface",
            "extract_slp" to "Sombras dos sprites", "extract_ai" to "Inteligência artificial", "extract_techtree" to "Árvore tecnológica",
        )
        var watching = true
        val watcher = thread(name = "prep-log") {
            var last = -1
            while (watching) {
                val text = runCatching { files.log.readText() }.getOrDefault("")
                val reached = steps.indexOfLast { text.contains(it) }
                if (reached != last && reached >= 0) {
                    last = reached
                    val label = steps.take(reached + 1).reversed().firstNotNullOfOrNull { labels[it] } ?: "Convertendo os dados"
                    files.writeStatus(GameFiles.Status.RUNNING, 0.45f + 0.5f * (reached + 1) / steps.size, "Preparando o jogo", "$label…")
                }
                Thread.sleep(300)
            }
        }
        val lib = File(applicationInfo.nativeLibraryDir, "libnostalgia_prep.so").absolutePath
        val code = Prep.runPython(
            files.pythonHome.absolutePath,
            File(game, "tools/data/nostalgia_prepare.py").absolutePath,
            arrayOf(lib, files.log.absolutePath, "--force"),
        )
        watching = false
        watcher.join()
        val log = runCatching { files.log.readText() }.getOrDefault("")
        if (code != 0 || !log.contains("NOSTALGIA_OK")) {
            throw IOException("O preparo dos dados falhou (código $code).")
        }

        files.writeStatus(GameFiles.Status.RUNNING, 0.97f, "Finalizando", "Liberando espaço…")
        GameLayout.prune(cd)
        File(game, "tools").deleteRecursively()
        File(game, "build").deleteRecursively()
        File(game, "build").mkdirs()
        files.markerFile.writeText(BuildConfig.DATA_VERSION.toString())
    }

    private fun extractDisc(files: GameFiles, uri: Uri, cd: File) {
        val pfd = contentResolver.openFileDescriptor(uri, "r") ?: throw IOException("Não foi possível abrir o arquivo escolhido")
        pfd.use {
            // O descritor do arquivo, aberto como um arquivo comum: lê o CD sem copiá-lo.
            val path = File("/proc/self/fd/${pfd.fd}")
            val disc = runCatching { DiscImage.open(path) }.getOrElse { first ->
                // Provedores que não permitem acesso aleatório (nuvem): copia antes.
                val copy = File(cacheDir, "disc.img")
                files.writeStatus(GameFiles.Status.RUNNING, null, "Lendo o CD", "Copiando a imagem…")
                contentResolver.openInputStream(uri)?.use { input -> copy.outputStream().use { input.copyTo(it, 1 shl 20) } }
                    ?: throw first
                DiscImage.open(copy)
            }
            disc.use { d ->
                d.extractAll(cd, include = { GameLayout.wanted(it.path) }) { done, total ->
                    val p = if (total > 0) done.toFloat() / total else 0f
                    files.writeStatus(GameFiles.Status.RUNNING, 0.4f * p, "Extraindo o CD (${d.volumeId})",
                        "${Format.bytes(done)} de ${Format.bytes(total)}")
                }
            }
            File(cacheDir, "disc.img").delete()
        }
    }

    /** A biblioteca padrão do Python (assets/prep/python.zip), extraída uma vez por versão do app. */
    private fun installPython(files: GameFiles) {
        val home = files.pythonHome
        val stamp = File(home, ".version")
        val version = BuildConfig.VERSION_CODE.toString()
        if (stamp.isFile && stamp.readText() == version) return
        home.deleteRecursively()
        home.mkdirs()
        val root = home.canonicalFile
        ZipInputStream(assets.open("prep/python.zip").buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val out = File(root, entry.name)
                if (!out.canonicalPath.startsWith(root.path)) continue
                if (entry.isDirectory) out.mkdirs() else {
                    out.parentFile?.mkdirs()
                    out.outputStream().use { zip.copyTo(it) }
                }
            }
        }
        stamp.writeText(version)
    }

    private fun copyAssets(from: String, to: File) {
        to.mkdirs()
        for (name in assets.list(from).orEmpty()) {
            assets.open("$from/$name").use { input -> File(to, name).outputStream().use { input.copyTo(it) } }
        }
    }

    private fun startInForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Preparo do jogo", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_nostalgia)
            .setContentTitle("Preparando o Age of Nostalgia")
            .setContentText("Extraindo e convertendo os arquivos do CD…")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(1, n)
        }
    }

    companion object {
        private const val CHANNEL = "prep"

        fun start(context: Context, disc: Uri?) {
            val intent = Intent(context, PrepService::class.java).setData(disc).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startForegroundService(intent)
        }
    }
}
