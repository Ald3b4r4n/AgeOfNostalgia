package io.github.ald3b4r4n.nostalgia.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import io.github.ald3b4r4n.nostalgia.core.DiscImage
import io.github.ald3b4r4n.nostalgia.core.Format
import io.github.ald3b4r4n.nostalgia.core.GameLayout
import io.github.ald3b4r4n.nostalgia.core.ImageFilter
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.core.ReleaseAsset
import io.github.ald3b4r4n.nostalgia.core.ReleaseInfo
import io.github.ald3b4r4n.nostalgia.core.SaveManager
import io.github.ald3b4r4n.nostalgia.core.Settings
import io.github.ald3b4r4n.nostalgia.ui.DataState
import io.github.ald3b4r4n.nostalgia.ui.ImportSource
import io.github.ald3b4r4n.nostalgia.ui.Platform
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import kotlin.system.exitProcess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * O launcher no Windows. Mantém em %LOCALAPPDATA%\AgeOfNostalgia\game o layout que o
 * motor espera (build\OpenAoK.exe lê ..\assets e ..\original_game_1999) e prepara os
 * dados com o Python embutido e as ferramentas do OpenAoK, que vêm dentro do pacote.
 */
class DesktopPlatform(private val window: () -> Frame?) : Platform {
    override val appVersion = BuildInfo.VERSION
    override val isDesktop = true

    private val home = File(System.getenv("LOCALAPPDATA") ?: System.getProperty("user.home"), "AgeOfNostalgia")
    private val game = File(home, "game")
    private val marker = File(game, ".nostalgia-data")
    private val log = File(home, "prepare.log")

    /** Recursos empacotados (motor e Python); em desenvolvimento, os da build do Gradle. */
    private val resources: File = System.getProperty("compose.application.resources.dir")?.let(::File)
        ?: File("desktop/build/runtimeResources/windows").takeIf { it.isDirectory }
        ?: File("build/runtimeResources/windows")

    override val settings = Settings(File(home, "launcher.properties"))

    /** O SDL_GetPrefPath("OpenAoK", "SaveGame") do motor no Windows. */
    override val saves = SaveManager(File(System.getenv("APPDATA") ?: home.path, "OpenAoK/SaveGame"))

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var process: Process? = null
    @Volatile private var cancelled = false

    private val state = MutableStateFlow<DataState>(DataState.Missing)
    override val dataState: StateFlow<DataState> = state

    override val importSources = listOf(
        ImportSource("disc", "Escolher imagem do CD", ".iso, .bin, .b6i, .img, .mdf"),
        ImportSource("folder", "Escolher pasta ou drive do CD", "CD no leitor, imagem montada ou cópia"),
    )

    init {
        refreshData()
    }

    override fun refreshData() {
        if (job?.isActive == true) return
        state.value = if (marker.isFile && File(game, "build/OpenAoK.exe").isFile) {
            DataState.Ready(GameLayout.size(game), game.absolutePath)
        } else {
            DataState.Missing
        }
    }

    override fun startImport(sourceId: String) {
        SwingUtilities.invokeLater {
            val source = when (sourceId) {
                "folder" -> pickFolder()
                else -> pickImage()
            } ?: return@invokeLater
            job = scope.launch { runImport(source) }
        }
    }

    private fun pickImage(): File? {
        val dialog = FileDialog(window(), "Imagem do CD do Age of Kings", FileDialog.LOAD)
        dialog.setFilenameFilter { _, name -> name.substringAfterLast('.', "").lowercase() in DiscImage.EXTENSIONS }
        dialog.file = "*.iso;*.bin;*.b6i;*.img;*.mdf"
        dialog.isVisible = true
        return dialog.file?.let { File(dialog.directory, it) }
    }

    private fun pickFolder(): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Pasta ou drive do CD do Age of Kings"
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        }
        return if (chooser.showOpenDialog(window()) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
    }

    /** Importa sem interface (`AgeOfNostalgia.exe --import <imagem ou pasta>`). */
    fun importBlocking(source: File): DataState {
        runImport(source)
        return state.value
    }

    private fun runImport(source: File) {
        cancelled = false
        try {
            marker.delete()
            log.delete()
            val cd = File(game, GameLayout.CD_DIR)
            work("Lendo o CD", "Preparando a pasta…", null)
            installEngine()
            cd.deleteRecursively()
            File(game, "assets").deleteRecursively()
            if (source.isDirectory) copyFolder(source, cd) else extractImage(source, cd)
            val missing = GameLayout.missing(cd)
            if (missing.isNotEmpty()) {
                throw IOException("Este disco não parece ser o Age of Empires II: The Age of Kings (faltam ${missing.joinToString()}).")
            }
            prepare()
            work("Finalizando", "Liberando espaço…", 0.98f)
            GameLayout.prune(cd)
            marker.writeText(BuildInfo.ENGINE)
            state.value = DataState.Ready(GameLayout.size(game), game.absolutePath)
        } catch (e: Throwable) {
            state.value = if (cancelled) DataState.Missing else DataState.Failed(e.message ?: e.javaClass.simpleName, log.takeIf { it.isFile }?.readText())
        }
    }

    private fun work(title: String, detail: String, progress: Float?) {
        state.value = DataState.Working(title, detail, progress)
    }

    /** Copia o motor e as ferramentas do pacote para a pasta do jogo (a cada versão). */
    private fun installEngine() {
        val engine = File(resources, "engine")
        if (!File(engine, "build/OpenAoK.exe").isFile) throw IOException("Motor não encontrado no pacote ($engine)")
        File(game, "build").mkdirs()
        engine.walkTopDown().filter { it.isFile }.forEach { f ->
            val target = File(game, f.relativeTo(engine).path)
            target.parentFile.mkdirs()
            f.copyTo(target, overwrite = true)
        }
    }

    private fun extractImage(image: File, cd: File) {
        DiscImage.open(image).use { disc ->
            disc.extractAll(cd, include = { GameLayout.wanted(it.path) }, isCancelled = { cancelled }) { done, total ->
                work("Extraindo o CD (${disc.volumeId})", "${Format.bytes(done)} de ${Format.bytes(total)}", 0.4f * done / total.coerceAtLeast(1))
            }
        }
    }

    private fun copyFolder(source: File, cd: File) {
        val files = source.walkTopDown().filter { it.isFile }
            .map { it to it.relativeTo(source).invariantSeparatorsPath }
            .filter { GameLayout.wanted(it.second) }.toList()
        val total = files.sumOf { it.first.length() }.coerceAtLeast(1)
        var done = 0L
        for ((f, rel) in files) {
            if (cancelled) throw InterruptedException()
            // Como no CD: nomes em maiúsculas.
            val target = File(cd, rel.uppercase())
            target.parentFile.mkdirs()
            f.copyTo(target, overwrite = true)
            done += f.length()
            work("Copiando o CD", "${Format.bytes(done)} de ${Format.bytes(total)}", 0.4f * done / total)
        }
    }

    /** prepare_data.py do OpenAoK, com o Python embutido. */
    private fun prepare() {
        val python = File(resources, "python/python.exe")
        if (!python.isFile) throw IOException("Python embutido não encontrado ($python)")
        work("Preparando o jogo", "Descompactando o EMPIRES2.CAB…", 0.42f)
        val steps = listOf("unpacking", "reading", "extract_tables", "extract_language", "extract_rules", "extract_terrain",
            "extract_interface", "extract_animation", "extract_slp", "extract_annexes", "generate_annex", "extract_building",
            "extract_blendmasks", "extract_ai", "extract_techtree", "extract_hotkeys", "extract_connections", "Game data ready")
        val p = ProcessBuilder(python.absolutePath, "-u", File(game, "tools/data/prepare_data.py").absolutePath, "--force")
            .directory(game).redirectErrorStream(true).start()
        process = p
        log.parentFile.mkdirs()
        log.bufferedWriter().use { out ->
            p.inputStream.bufferedReader().forEachLine { line ->
                out.appendLine(line)
                out.flush()
                val i = steps.indexOfFirst { line.contains(it) }
                if (i >= 0) work("Preparando o jogo", line.trim().removePrefix("==> "), 0.45f + 0.5f * (i + 1) / steps.size)
            }
        }
        val code = p.waitFor()
        process = null
        if (code != 0) throw IOException("O preparo dos dados falhou (código $code).")
    }

    override fun cancelImport() {
        cancelled = true
        process?.destroyForcibly()
        state.value = DataState.Missing
    }

    override fun removeGameData() {
        scope.launch {
            listOf("assets", GameLayout.CD_DIR).forEach { File(game, it).deleteRecursively() }
            marker.delete()
            refreshData()
        }
    }

    override fun play(options: LaunchOptions, filter: ImageFilter) {
        val exe = File(game, "build/OpenAoK.exe")
        if (!exe.isFile) throw IOException("O motor não está instalado: importe o CD de novo.")
        // Atualiza o motor se o launcher trouxe uma versão nova.
        if (marker.readText().trim() != BuildInfo.ENGINE) {
            installEngine()
            marker.writeText(BuildInfo.ENGINE)
        }
        ProcessBuilder(listOf(exe.absolutePath) + options.arguments(desktop = true))
            .directory(exe.parentFile)
            .redirectErrorStream(true)
            .redirectOutput(File(home, "game.log"))
            .apply { environment()["SDL_RENDER_SCALE_QUALITY"] = filter.hint }
            .start()
    }

    override fun imageResource(name: String): ImageBitmap? = runCatching {
        javaClass.classLoader.getResourceAsStream(name)?.use { ImageIO.read(it).toComposeImageBitmap() }
    }.getOrNull()

    override fun copyText(text: String) {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
    }

    override val canOpenFolders = true

    override fun openFolder(dir: File) {
        runCatching { Desktop.getDesktop().open(dir) }
    }

    override val updateDir: File get() = File(home, "updates").apply { mkdirs() }

    override fun pickUpdateAsset(release: ReleaseInfo): ReleaseAsset? = release.asset { it.endsWith("-windows-setup.exe") }

    override fun installUpdate(file: File) {
        ProcessBuilder(file.absolutePath).start()
        exitProcess(0)
    }
}
