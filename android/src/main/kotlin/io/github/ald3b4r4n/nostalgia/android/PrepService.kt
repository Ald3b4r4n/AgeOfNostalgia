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
import io.github.ald3b4r4n.nostalgia.core.Settings
import java.io.File
import java.io.IOException
import java.util.zip.ZipInputStream
import kotlin.concurrent.thread
import kotlin.system.exitProcess
import io.github.ald3b4r4n.nostalgia.core.tr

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
        Settings(File(filesDir, "launcher.properties")) // idioma do launcher neste processo
        startInForeground()
        val uri = intent?.data
        thread(name = "prep") {
            val files = GameFiles(this)
            val code = try {
                run(files, uri)
                files.writeStatus(GameFiles.Status.DONE, 1f, tr("Pronto", "Listo", "Done"), "")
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
            files.writeStatus(GameFiles.Status.RUNNING, null, tr("Lendo o CD", "Leyendo el CD", "Reading the CD"), tr("Abrindo a imagem…", "Abriendo la imagen…", "Opening the image…"))
            game.listFiles()?.forEach { if (it.name != "build") it.deleteRecursively() }
            extractDisc(files, uri, cd)
        }
        val missing = GameLayout.missing(cd)
        if (missing.isNotEmpty()) {
            throw IOException(tr("Este disco não parece ser o Age of Empires II: The Age of Kings (faltam ${missing.joinToString()}).", "Este disco no parece ser Age of Empires II: The Age of Kings (faltan ${missing.joinToString()}).", "This disc does not look like Age of Empires II: The Age of Kings (missing ${missing.joinToString()})."))
        }

        files.writeStatus(GameFiles.Status.RUNNING, 0.42f, tr("Preparando o jogo", "Preparando el juego", "Preparing the game"), tr("Instalando as ferramentas de preparo…", "Instalando las herramientas de preparación…", "Installing the setup tools…"))
        installPython(files)
        copyAssets("prep/tools/data", File(game, "tools/data"))
        copyAssets("prep/fonts", File(game, "fonts"))

        // Acompanha o log do Python para mostrar o progresso.
        val steps = listOf("unpacking", "reading", "extract_tables", "extract_language", "extract_rules", "extract_terrain",
            "extract_interface", "extract_animation", "extract_slp", "extract_annexes", "generate_annex", "extract_building",
            "extract_blendmasks", "extract_ai", "extract_techtree", "extract_hotkeys", "extract_connections", "Game data ready")
        val labels = mapOf(
            "unpacking" to tr("Descompactando o EMPIRES2.CAB", "Descomprimiendo EMPIRES2.CAB", "Unpacking EMPIRES2.CAB"), "reading" to tr("Lendo as regras do jogo (EMPIRES2.DAT)", "Leyendo las reglas del juego (EMPIRES2.DAT)", "Reading the game rules (EMPIRES2.DAT)"),
            "extract_language" to tr("Textos do jogo", "Textos del juego", "Game text"), "extract_terrain" to tr("Terrenos", "Terrenos", "Terrain"), "extract_interface" to tr("Interface", "Interfaz", "Interface"),
            "extract_slp" to tr("Sombras dos sprites", "Sombras de los sprites", "Sprite shadows"), "extract_ai" to tr("Inteligência artificial", "Inteligencia artificial", "Artificial intelligence"), "extract_techtree" to tr("Árvore tecnológica", "Árbol tecnológico", "Tech tree"),
        )
        var watching = true
        val watcher = thread(name = "prep-log") {
            var last = -1
            while (watching) {
                val text = runCatching { files.log.readText() }.getOrDefault("")
                val reached = steps.indexOfLast { text.contains(it) }
                if (reached != last && reached >= 0) {
                    last = reached
                    val label = steps.take(reached + 1).reversed().firstNotNullOfOrNull { labels[it] } ?: tr("Convertendo os dados", "Convirtiendo los datos", "Converting the data")
                    files.writeStatus(GameFiles.Status.RUNNING, 0.45f + 0.5f * (reached + 1) / steps.size, tr("Preparando o jogo", "Preparando el juego", "Preparing the game"), "$label…")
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
            throw IOException(tr("O preparo dos dados falhou (código $code).", "La preparación de los datos falló (código $code).", "Data preparation failed (code $code)."))
        }

        files.writeStatus(GameFiles.Status.RUNNING, 0.97f, tr("Finalizando", "Finalizando", "Finishing"), tr("Liberando espaço…", "Liberando espacio…", "Freeing up space…"))
        GameLayout.prune(cd)
        File(game, "tools").deleteRecursively()
        File(game, "build").deleteRecursively()
        File(game, "build").mkdirs()
        files.markerFile.writeText(BuildConfig.DATA_VERSION.toString())
    }

    private fun extractDisc(files: GameFiles, uri: Uri, cd: File) {
        val pfd = contentResolver.openFileDescriptor(uri, "r") ?: throw IOException(tr("Não foi possível abrir o arquivo escolhido", "No se pudo abrir el archivo elegido", "Could not open the chosen file"))
        pfd.use {
            // O descritor do arquivo, aberto como um arquivo comum: lê o CD sem copiá-lo.
            val path = File("/proc/self/fd/${pfd.fd}")
            val disc = runCatching { DiscImage.open(path) }.getOrElse { first ->
                // Provedores que não permitem acesso aleatório (nuvem): copia antes.
                val copy = File(cacheDir, "disc.img")
                files.writeStatus(GameFiles.Status.RUNNING, null, tr("Lendo o CD", "Leyendo el CD", "Reading the CD"), tr("Copiando a imagem…", "Copiando la imagen…", "Copying the image…"))
                contentResolver.openInputStream(uri)?.use { input -> copy.outputStream().use { input.copyTo(it, 1 shl 20) } }
                    ?: throw first
                DiscImage.open(copy)
            }
            disc.use { d ->
                d.extractAll(cd, include = { GameLayout.wanted(it.path) }) { done, total ->
                    val p = if (total > 0) done.toFloat() / total else 0f
                    files.writeStatus(GameFiles.Status.RUNNING, 0.4f * p, tr("Extraindo o CD (${d.volumeId})", "Extrayendo el CD (${d.volumeId})", "Extracting the CD (${d.volumeId})"),
                        tr("${Format.bytes(done)} de ${Format.bytes(total)}", "${Format.bytes(done)} de ${Format.bytes(total)}", "${Format.bytes(done)} of ${Format.bytes(total)}"))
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
        nm.createNotificationChannel(NotificationChannel(CHANNEL, tr("Preparo do jogo", "Preparación del juego", "Game setup"), NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_nostalgia)
            .setContentTitle(tr("Preparando o Age of Nostalgia", "Preparando Age of Nostalgia", "Preparing Age of Nostalgia"))
            .setContentText(tr("Extraindo e convertendo os arquivos do CD…", "Extrayendo y convirtiendo los archivos del CD…", "Extracting and converting the CD files…"))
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
