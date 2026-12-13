package io.github.ald3b4r4n.nostalgia.android

import android.content.Context
import java.io.File

/**
 * Onde ficam os dados do jogo no celular. O motor entra em filesDir/game/build e lê
 * ../assets, ../original_game_1999 e ../fonts (src/main.cpp do OpenAoK).
 */
class GameFiles(context: Context) {
    val root: File = context.filesDir
    val gameDir = File(root, "game")
    val pythonHome = File(root, "python")
    val markerFile = File(gameDir, ".nostalgia-data")
    private val prepDir = File(root, "prep").apply { mkdirs() }
    val log = File(prepDir, "prepare.log")
    private val statusFile = File(prepDir, "status")

    /**
     * Pasta dos jogos salvos: no Android o SDL_GetPrefPath ignora o nome pedido e devolve a
     * pasta interna do app, então o motor grava os .gam/.mgl direto em filesDir.
     */
    val saveDir: File = root

    enum class Status { RUNNING, DONE, FAILED }

    data class PrepStatus(val status: Status, val progress: Float?, val title: String, val detail: String, val updated: Long)

    fun isReady(): Boolean = markerFile.isFile && markerFile.readText().trim() == BuildConfig.DATA_VERSION.toString()

    fun writeStatus(status: Status, progress: Float?, title: String, detail: String) {
        val tmp = File(statusFile.path + ".tmp")
        tmp.writeText(listOf(status.name, progress?.toString() ?: "", title.replace('\n', ' '), detail).joinToString("\n"))
        tmp.renameTo(statusFile)
    }

    fun readStatus(): PrepStatus? {
        if (!statusFile.isFile) return null
        val lines = runCatching { statusFile.readText() }.getOrNull()?.split('\n', limit = 4) ?: return null
        if (lines.size < 4) return null
        val status = runCatching { Status.valueOf(lines[0]) }.getOrNull() ?: return null
        return PrepStatus(status, lines[1].toFloatOrNull(), lines[2], lines[3], statusFile.lastModified())
    }

    fun clearStatus() {
        statusFile.delete()
    }
}
