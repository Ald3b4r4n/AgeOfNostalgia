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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Screen(val label: String, val icon: ImageVector) {
    HOME("Início", Icons.Rounded.Castle),
    QUICK("Partida", Icons.Rounded.Map),
    CHEATS("Cheats", Icons.Rounded.AutoFixHigh),
    SAVES("Saves", Icons.Rounded.Save),
    SETTINGS("Ajustes", Icons.Rounded.Tune),
    ABOUT("Sobre", Icons.Rounded.Info),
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
            toast("Prepare os dados do jogo primeiro, na tela Início.")
            go(Screen.HOME)
            return
        }
        runCatching { platform.play(o, _filter.value) }.onFailure { toast(it.message ?: "Não foi possível iniciar o jogo") }
    }
}
