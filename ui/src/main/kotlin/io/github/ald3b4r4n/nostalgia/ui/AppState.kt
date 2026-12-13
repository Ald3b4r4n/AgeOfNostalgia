package io.github.ald3b4r4n.nostalgia.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.ald3b4r4n.nostalgia.core.ImageFilter
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.core.Language
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import io.github.ald3b4r4n.nostalgia.core.tr

enum class Screen(private val pt: String, private val es: String, private val en: String, val icon: ImageVector) {
    HOME("Início", "Inicio", "Home", Icons.Rounded.Castle),
    QUICK("Partida", "Partida", "Match", Icons.Rounded.Map),
    CHEATS("Cheats", "Trucos", "Cheats", Icons.Rounded.AutoFixHigh),
    SAVES("Saves", "Partidas", "Saves", Icons.Rounded.Save),
    SETTINGS("Ajustes", "Ajustes", "Settings", Icons.Rounded.Tune),
    ABOUT("Sobre", "Info", "About", Icons.Rounded.Info);

    val label: String get() = tr(pt, es, en)
}

class AppState(val platform: Platform, scope: CoroutineScope) {
    val updater = Updater(platform, scope)

    private val _screen = MutableStateFlow(Screen.HOME)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _options = MutableStateFlow(platform.settings.options)
    val options: StateFlow<LaunchOptions> = _options.asStateFlow()

    private val _filter = MutableStateFlow(platform.settings.filter)
    val filter: StateFlow<ImageFilter> = _filter.asStateFlow()

    private val _dark = MutableStateFlow(platform.settings.darkTheme)
    val dark: StateFlow<Boolean> = _dark.asStateFlow()

    private val _language = MutableStateFlow(platform.settings.language)
    val language: StateFlow<Language> = _language.asStateFlow()

    private val _autoUpdate = MutableStateFlow(platform.settings.autoUpdate)
    val autoUpdate: StateFlow<Boolean> = _autoUpdate.asStateFlow()

    /** Incrementado quando os saves mudam, para as telas relerem a pasta. */
    private val _savesVersion = MutableStateFlow(0)
    val savesVersion: StateFlow<Int> = _savesVersion.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        if (_autoUpdate.value) updater.check(silent = true)
    }

    fun go(screen: Screen) {
        _screen.value = screen
        if (screen == Screen.SAVES) savesChanged()
    }

    fun onBack() = go(Screen.HOME)

    fun updateOptions(change: (LaunchOptions) -> LaunchOptions) {
        val next = change(_options.value)
        _options.value = next
        platform.settings.options = next
    }

    fun setFilter(f: ImageFilter) {
        _filter.value = f
        platform.settings.filter = f
    }

    fun setDark(v: Boolean) {
        _dark.value = v
        platform.settings.darkTheme = v
    }

    fun setLanguage(v: Language) {
        platform.settings.language = v
        _language.value = v
    }

    fun setAutoUpdate(v: Boolean) {
        _autoUpdate.value = v
        platform.settings.autoUpdate = v
    }

    fun savesChanged() {
        _savesVersion.value++
    }

    fun toast(text: String) {
        _message.value = text
    }

    fun messageShown() {
        _message.value = null
    }

    /** Menu principal do jogo (campanhas, partidas, multiplayer, editor). */
    fun playMenu() = launch(_options.value.copy(quickGame = false))

    fun playQuick() = launch(_options.value.copy(quickGame = true))

    fun load(path: String) = launch(_options.value.copy(quickGame = false, load = path))

    private fun launch(o: LaunchOptions) {
        if (platform.dataState.value !is DataState.Ready) {
            toast(tr("Prepare os dados do jogo primeiro, na tela Início.", "Prepara primero los datos del juego, en la pantalla Inicio.", "Prepare the game data first, on the Home screen."))
            go(Screen.HOME)
            return
        }
        runCatching { platform.play(o, _filter.value) }.onFailure { toast(it.message ?: tr("Não foi possível iniciar o jogo", "No se pudo iniciar el juego", "Could not start the game")) }
    }
}
