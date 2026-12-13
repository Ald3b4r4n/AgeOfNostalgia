package io.github.ald3b4r4n.nostalgia.ui

import androidx.compose.ui.graphics.ImageBitmap
import io.github.ald3b4r4n.nostalgia.core.ImageFilter
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.core.ReleaseAsset
import io.github.ald3b4r4n.nostalgia.core.ReleaseInfo
import io.github.ald3b4r4n.nostalgia.core.SaveManager
import io.github.ald3b4r4n.nostalgia.core.Settings
import java.io.File
import kotlinx.coroutines.flow.StateFlow

/** Situação dos dados do jogo (preparados a partir do CD do próprio usuário). */
sealed interface DataState {
    data object Missing : DataState
    data class Working(val title: String, val detail: String, val progress: Float?) : DataState
    data class Ready(val sizeBytes: Long, val location: String) : DataState
    data class Failed(val message: String, val log: String? = null) : DataState
}

/** Uma forma de trazer o jogo: imagem do CD, pasta do CD... */
data class ImportSource(val id: String, val title: String, val subtitle: String)

/** Recursos que dependem do sistema (arquivos, o motor, atualização). */
interface Platform {
    val appVersion: String
    val isDesktop: Boolean
    val settings: Settings
    val saves: SaveManager

    val dataState: StateFlow<DataState>
    val importSources: List<ImportSource>
    fun startImport(sourceId: String)
    fun cancelImport()
    fun removeGameData()
    fun refreshData() {}

    /** Inicia o motor com estas opções. */
    fun play(options: LaunchOptions, filter: ImageFilter)

    fun imageResource(name: String): ImageBitmap?
    fun copyText(text: String)
    val canOpenFolders: Boolean get() = false
    fun openFolder(dir: File) {}

    // ---- Atualização automática pelo GitHub Releases
    val updateDir: File
    fun pickUpdateAsset(release: ReleaseInfo): ReleaseAsset?
    fun verifyUpdate(file: File) {}
    fun canInstallUpdates(): Boolean = true
    fun requestInstallPermission() {}
    fun installUpdate(file: File)
}
