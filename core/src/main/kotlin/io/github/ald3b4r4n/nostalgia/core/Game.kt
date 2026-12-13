package io.github.ald3b4r4n.nostalgia.core

import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties
import java.util.zip.CRC32

object Format {
    private val units = arrayOf("B", "KB", "MB", "GB", "TB")
    private val locale = Locale.forLanguageTag("pt-BR")

    fun bytes(value: Long): String {
        if (value < 1024) return "$value B"
        var v = value.toDouble()
        var i = 0
        while (v >= 1024 && i < units.lastIndex) {
            v /= 1024
            i++
        }
        val pattern = if (v >= 100) "%.0f %s" else if (v >= 10) "%.1f %s" else "%.2f %s"
        return String.format(locale, pattern, v, units[i])
    }

    fun percent(progress: Float): String {
        val p = (progress * 100).coerceIn(0f, 100f)
        return if (p >= 100f || p == 0f) "${p.toInt()}%" else String.format(locale, "%.1f%%", p)
    }

    fun date(millis: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm", locale).format(Date(millis))
}

/** Um código de trapaça do jogo original, digitado no chat durante a partida. */
data class Cheat(val code: String, val title: String, val description: String, val category: Category) {
    enum class Category(val label: String) { RESOURCES("Recursos"), MAP("Mapa"), UNITS("Unidades"), GAME("Partida") }
}

/** Os códigos que o motor reconhece (src/ecs/Cheats.cpp do OpenAoK). */
object Cheats {
    val all = listOf(
        Cheat("cheese steak jimmy's", "+1000 de comida", "Adiciona 1000 de comida ao seu estoque.", Cheat.Category.RESOURCES),
        Cheat("lumberjack", "+1000 de madeira", "Adiciona 1000 de madeira ao seu estoque.", Cheat.Category.RESOURCES),
        Cheat("robin hood", "+1000 de ouro", "Adiciona 1000 de ouro ao seu estoque.", Cheat.Category.RESOURCES),
        Cheat("rock on", "+1000 de pedra", "Adiciona 1000 de pedra ao seu estoque.", Cheat.Category.RESOURCES),
        Cheat("marco", "Revelar mapa", "Mostra o mapa inteiro (repita para desligar).", Cheat.Category.MAP),
        Cheat("polo", "Sem névoa de guerra", "Remove a névoa de guerra (repita para desligar).", Cheat.Category.MAP),
        Cheat("aegis", "Construção instantânea", "Construções, treinos, pesquisas e coleta acontecem na hora.", Cheat.Category.GAME),
        Cheat("natural wonders", "Controlar a natureza", "Os animais selvagens passam a obedecer você.", Cheat.Category.UNITS),
        Cheat("how do you turn this on", "Carro com metralhadora", "Cria um carro blindado perto do Centro da Cidade.", Cheat.Category.UNITS),
        Cheat("to smithereens", "Sabotador", "Cria um sabotador com explosivos.", Cheat.Category.UNITS),
        Cheat("i r winner", "Vencer a partida", "Vitória imediata.", Cheat.Category.GAME),
        Cheat("black death", "Peste negra", "Destrói todos os inimigos.", Cheat.Category.GAME),
        Cheat("wimpywimpywimpy", "Desistir", "Destrói tudo o que é seu.", Cheat.Category.GAME),
    )
}

/** Opções de uma partida rápida e da janela, convertidas na linha de comando do motor. */
data class LaunchOptions(
    val quickGame: Boolean = false,
    val map: String = "Arabia",
    val size: String = "small",
    val difficulty: String = "moderate",
    val resources: String = "standard",
    val age: String = "dark",
    val reveal: String = "normal",
    val population: Int = 75,
    val seats: Int = 2,
    val cheats: Boolean = true,
    val load: String? = null,
    val scenario: String? = null,
    val widescreen: Boolean = true,
    val fullscreen: Boolean = true,
    val resolution: String = "1024x768",
    val vsync: Boolean = true,
    val showFps: Boolean = false,
    val mute: Boolean = false,
) {
    fun arguments(desktop: Boolean): List<String> = buildList {
        if (load != null) { add("--load"); add(load) }
        else if (scenario != null) { add("--scenario"); add(scenario) }
        else if (quickGame) {
            addAll(listOf("--game", "--map", map, "--size", this@LaunchOptions.size, "--difficulty", difficulty, "--resources", resources,
                "--age", age, "--reveal", reveal, "--population", population.toString(), "--seats", seats.toString()))
            if (cheats) add("--cheats")
        }
        if (widescreen) add("--widescreen")
        if (desktop) add(if (fullscreen) "--fullscreen" else "--windowed")
        add("--resolution"); add(resolution)
        add(if (vsync) "--vsync" else "--no-vsync")
        if (showFps) add("--fps")
        if (mute) add("--mute")
    }

    companion object {
        val MAPS = listOf("Arabia", "Archipelago", "Baltic", "BlackForest", "Coastal", "Continental", "CraterLake",
            "Fortress", "GoldRush", "Highland", "Islands", "Mediterranean", "Migration", "Nomad", "Rivers", "TeamIslands")
        val SIZES = listOf("tiny" to "Minúsculo", "small" to "Pequeno", "medium" to "Médio", "normal" to "Normal",
            "large" to "Grande", "giant" to "Gigante")
        val DIFFICULTIES = listOf("easiest" to "Muito fácil", "easy" to "Fácil", "moderate" to "Moderado",
            "hard" to "Difícil", "hardest" to "Muito difícil")
        val RESOURCES = listOf("standard" to "Padrão", "low" to "Baixo", "medium" to "Médio", "high" to "Alto")
        val AGES = listOf("dark" to "Idade das Trevas", "feudal" to "Idade Feudal", "castle" to "Idade dos Castelos",
            "imperial" to "Idade Imperial")
        val REVEAL = listOf("normal" to "Normal", "explored" to "Explorado", "all" to "Tudo visível")
        val RESOLUTIONS = listOf("800x600", "1024x768", "1280x1024")
        val POPULATIONS = listOf(25, 50, 75, 100, 125, 150, 175, 200, 300, 500, 1000)
    }
}

/**
 * Filtro dos gráficos ao dar zoom (dica SDL_RENDER_SCALE_QUALITY do SDL). O quadro final
 * o motor já escala sozinho: sem filtro em escala inteira, bilinear nas demais.
 */
/**
 * Como a imagem pronta do jogo é ampliada até a tela (NOSTALGIA_UPSCALE no motor).
 * Só o último passo: o terreno e os sprites mantêm o filtro do próprio motor.
 */
enum class ImageFilter(val hint: String, val label: String, val description: String) {
    BEST("auto", "Automático", "Nítido quando a tela é múltipla exata da resolução do jogo; suave nas demais."),
    SHARP("sharp", "Nítido", "Pixels quadrados, sem nenhum filtro. Pode serrilhar em escalas quebradas."),
    SMOOTH("smooth", "Suave (bilinear)", "A imagem ampliada é suavizada, sem serrilhado, mas fica um pouco borrada."),
    PIXEL("pixel", "Pixel art suave", "Pixels nítidos com as bordas alisadas: o melhor para pixel art em qualquer escala."),
    BICUBIC("bicubic", "Bicúbico", "Ampliação Catmull-Rom: mais nítida que a bilinear, sem pixels quadrados."),
    FSR("fsr", "FSR (nitidez AMD)", "Ampliação Lanczos com o realce RCAS do AMD FSR 1.0. Mais nítido em telas grandes."),
    CRT("crt", "CRT (tubo)", "Linhas de varredura e máscara de fósforo de um monitor de tubo dos anos 90."),
}

/** Configurações do launcher, guardadas num arquivo .properties. */
class Settings(private val file: File) {
    private val props = Properties().apply { if (file.isFile) file.inputStream().use { load(it) } }

    fun string(key: String, default: String) = props.getProperty(key) ?: default
    fun bool(key: String, default: Boolean) = props.getProperty(key)?.toBooleanStrictOrNull() ?: default
    fun int(key: String, default: Int) = props.getProperty(key)?.toIntOrNull() ?: default

    fun set(key: String, value: Any) {
        props.setProperty(key, value.toString())
        file.parentFile?.mkdirs()
        file.outputStream().use { props.store(it, "Age of Nostalgia") }
    }

    var options: LaunchOptions
        get() {
            val d = LaunchOptions()
            return LaunchOptions(
                map = string("map", d.map), size = string("size", d.size), difficulty = string("difficulty", d.difficulty),
                resources = string("resources", d.resources), age = string("age", d.age), reveal = string("reveal", d.reveal),
                population = int("population", d.population), seats = int("seats", d.seats), cheats = bool("cheats", d.cheats),
                widescreen = bool("widescreen", d.widescreen), fullscreen = bool("fullscreen", d.fullscreen),
                resolution = string("resolution", d.resolution), vsync = bool("vsync", d.vsync),
                showFps = bool("fps", d.showFps), mute = bool("mute", d.mute),
            )
        }
        set(o) {
            mapOf(
                "map" to o.map, "size" to o.size, "difficulty" to o.difficulty, "resources" to o.resources, "age" to o.age,
                "reveal" to o.reveal, "population" to o.population, "seats" to o.seats, "cheats" to o.cheats,
                "widescreen" to o.widescreen, "fullscreen" to o.fullscreen, "resolution" to o.resolution, "vsync" to o.vsync,
                "fps" to o.showFps, "mute" to o.mute,
            ).forEach { (k, v) -> props.setProperty(k, v.toString()) }
            file.parentFile?.mkdirs()
            file.outputStream().use { props.store(it, "Age of Nostalgia") }
        }

    var filter: ImageFilter
        get() = runCatching { ImageFilter.valueOf(string("filter", ImageFilter.SMOOTH.name)) }.getOrDefault(ImageFilter.SMOOTH)
        set(v) = set("filter", v.name)

    var darkTheme: Boolean
        get() = bool("dark", true)
        set(v) = set("dark", v)

    var autoUpdate: Boolean
        get() = bool("autoUpdate", true)
        set(v) = set("autoUpdate", v)
}

/** Um jogo salvo pelo motor (.gam) ou uma gravação (.mgl). */
data class SavedGame(val file: File, val name: String, val modified: Long, val size: Long, val isRecording: Boolean)

/** Um "save state": cópia de segurança de um jogo salvo, que pode ser restaurada depois. */
data class Snapshot(val file: File, val original: String, val taken: Long, val size: Long)

/**
 * Gerencia a pasta SaveGame do motor e os save states do launcher
 * (cópias com data e hora em SaveGame/.snapshots, que o motor não lista).
 */
class SaveManager(val saveDir: File) {
    private val snapDir get() = File(saveDir, ".snapshots")

    fun saves(): List<SavedGame> = saveDir.listFiles().orEmpty()
        .filter { it.isFile && (it.extension.equals("gam", true) || it.extension.equals("mgl", true)) }
        .map { SavedGame(it, it.nameWithoutExtension, it.lastModified(), it.length(), it.extension.equals("mgl", true)) }
        .sortedByDescending { it.modified }

    fun snapshots(): List<Snapshot> = snapDir.listFiles().orEmpty()
        .filter { it.isFile && it.name.contains("__") }
        .map { f ->
            val stamp = f.name.substringBefore("__").toLongOrNull() ?: f.lastModified()
            Snapshot(f, f.name.substringAfter("__"), stamp, f.length())
        }
        .sortedByDescending { it.taken }

    fun snapshot(save: SavedGame): Snapshot {
        snapDir.mkdirs()
        val now = System.currentTimeMillis()
        val target = File(snapDir, "${now}__${save.file.name}")
        save.file.copyTo(target, overwrite = true)
        return Snapshot(target, save.file.name, now, target.length())
    }

    /** Restaura o save state como um novo jogo salvo (nome com a data), sem apagar nada. */
    fun restore(snap: Snapshot): File {
        val base = snap.original.substringBeforeLast('.')
        val ext = snap.original.substringAfterLast('.', "gam")
        val stamp = SimpleDateFormat("yyyy-MM-dd HH.mm", Locale.ROOT).format(Date(snap.taken))
        var target = File(saveDir, "$base ($stamp).$ext")
        var i = 2
        while (target.exists()) target = File(saveDir, "$base ($stamp) $i.$ext").also { i++ }
        snap.file.copyTo(target)
        return target
    }

    fun delete(file: File) {
        if (file.canonicalPath.startsWith(saveDir.canonicalPath)) file.delete()
    }

    fun import(name: String, bytes: ByteArray): File {
        val clean = name.substringAfterLast('/').substringAfterLast('\\')
        if (!clean.endsWith(".gam", true) && !clean.endsWith(".mgl", true)) throw IOException("Use um arquivo .gam ou .mgl")
        saveDir.mkdirs()
        return File(saveDir, clean).also { it.writeBytes(bytes) }
    }
}

/**
 * O pacote de dados do jogo para celular (pasta "OpenAoK-data" do OpenAoK):
 * version.txt e manifest.txt com "CRC-32 tamanho caminho" de cada arquivo.
 */
object DataPackage {
    const val FOLDER = "OpenAoK-data"

    data class Item(val crc: Long, val size: Long, val path: String)

    fun parseManifest(text: String): List<Item> = text.lines().mapNotNull { line ->
        val parts = line.trim().split(' ', limit = 3)
        if (parts.size != 3) return@mapNotNull null
        val crc = parts[0].toLongOrNull(16) ?: return@mapNotNull null
        val size = parts[1].toLongOrNull() ?: return@mapNotNull null
        val path = parts[2]
        if (path.startsWith("/") || path.split('/').any { it == ".." }) throw IOException("Caminho inválido no manifesto: $path")
        Item(crc, size, path)
    }

    /** Copia [input] para [out] calculando o CRC-32; confere tamanho e CRC com o manifesto. */
    fun copyChecked(item: Item, input: java.io.InputStream, out: File, buffer: ByteArray, onBytes: (Int) -> Unit) {
        out.parentFile?.mkdirs()
        val crc = CRC32()
        var size = 0L
        input.use { ins ->
            out.outputStream().use { os ->
                while (true) {
                    val n = ins.read(buffer)
                    if (n < 0) break
                    os.write(buffer, 0, n)
                    crc.update(buffer, 0, n)
                    size += n
                    onBytes(n)
                }
            }
        }
        if (size != item.size || crc.value != item.crc) {
            out.delete()
            throw IOException("${item.path} está corrompido: copie o pacote de novo.")
        }
    }
}

/**
 * Como os arquivos do CD são organizados para o motor (o layout do OpenAoK):
 * pasta do jogo com original_game_1999/ (o CD), assets/ (preparado), fonts/ e build/.
 */
object GameLayout {
    const val CD_DIR = "original_game_1999"

    /** Partes do CD que o motor lê durante o jogo (package_data.py do OpenAoK). */
    val KEEP = listOf("SYSTEM/FONTS", "GOODIES", "GAME/AVI", "GAME/SOUND", "GAME/CAMPAIGN")

    /** Arquivos sem os quais o preparo não funciona. */
    val REQUIRED = listOf("GAME/EMPIRES2.CAB", "GAME/DATA/EMPIRES2.DAT", "GAME/LANGUAGE.DLL", "GAME/EMPIRES2.EXE")

    /** O que extrair do CD: a pasta GAME, as fontes e o cenário bônus (sem instaladores e DirectX). */
    fun wanted(path: String): Boolean {
        val p = path.uppercase()
        return p == "GAME" || p.startsWith("GAME/") ||
            p == "SYSTEM" || p == "SYSTEM/FONTS" || p.startsWith("SYSTEM/FONTS/") ||
            p == "GOODIES" || (p.startsWith("GOODIES/") && !p.endsWith(".EXE") && !p.startsWith("GOODIES/MSZONE"))
    }

    /** Confere se a pasta do CD é do Age of Kings; devolve o que falta. */
    fun missing(cd: File): List<String> = REQUIRED.filterNot { File(cd, it).isFile }

    /** Depois do preparo, apaga do CD copiado o que o motor não usa mais (como o EMPIRES2.CAB, já extraído). */
    fun prune(cd: File) {
        cd.walkBottomUp().forEach { f ->
            if (f == cd) return@forEach
            val rel = f.relativeTo(cd).invariantSeparatorsPath.uppercase()
            val kept = KEEP.any { rel == it || rel.startsWith("$it/") || it.startsWith("$rel/") }
            if (!kept) f.deleteRecursively()
        }
    }

    fun size(dir: File): Long = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}
