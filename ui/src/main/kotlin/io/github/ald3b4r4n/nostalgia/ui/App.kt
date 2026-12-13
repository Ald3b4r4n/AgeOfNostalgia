package io.github.ald3b4r4n.nostalgia.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.ui.components.Emblem
import io.github.ald3b4r4n.nostalgia.ui.screens.AboutScreen
import io.github.ald3b4r4n.nostalgia.ui.screens.CheatsScreen
import io.github.ald3b4r4n.nostalgia.ui.screens.HomeScreen
import io.github.ald3b4r4n.nostalgia.ui.screens.QuickGameScreen
import io.github.ald3b4r4n.nostalgia.ui.screens.SavesScreen
import io.github.ald3b4r4n.nostalgia.ui.screens.SettingsScreen
import io.github.ald3b4r4n.nostalgia.ui.theme.NostalgiaTheme

/**
 * Raiz da interface, compartilhada pelo Android e pelo Windows. Responsiva:
 * barra inferior no celular em pé, trilho lateral em telas mais largas
 * (celular deitado, tablet e PC).
 */
@Composable
fun NostalgiaApp(state: AppState) {
    val dark by state.dark.collectAsState()
    NostalgiaTheme(dark) {
        val screen by state.screen.collectAsState()
        val message by state.message.collectAsState()
        val snackbar = remember { SnackbarHostState() }
        LaunchedEffect(message) {
            message?.let {
                snackbar.showSnackbar(it)
                state.messageShown()
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            val wide = maxWidth >= 600.dp
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0),
                snackbarHost = { SnackbarHost(snackbar) },
                bottomBar = {
                    if (!wide) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                            Screen.entries.forEach { s ->
                                NavigationBarItem(
                                    selected = s == screen,
                                    onClick = { state.go(s) },
                                    icon = { Icon(s.icon, s.label) },
                                    label = { Text(s.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                Row(Modifier.fillMaxSize().padding(padding).windowInsetsPadding(WindowInsets.safeDrawing)) {
                    if (wide) {
                        NavigationRail(
                            Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            header = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(Modifier.height(8.dp))
                                    Emblem(48.dp)
                                }
                            },
                        ) {
                            Spacer(Modifier.weight(1f))
                            Screen.entries.forEach { s ->
                                NavigationRailItem(
                                    selected = s == screen,
                                    onClick = { state.go(s) },
                                    icon = { Icon(s.icon, s.label) },
                                    label = { Text(s.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        AnimatedContent(screen, transitionSpec = { fadeIn() togetherWith fadeOut() }) { s ->
                            when (s) {
                                Screen.HOME -> HomeScreen(state, wide)
                                Screen.QUICK -> QuickGameScreen(state)
                                Screen.CHEATS -> CheatsScreen(state)
                                Screen.SAVES -> SavesScreen(state)
                                Screen.SETTINGS -> SettingsScreen(state)
                                Screen.ABOUT -> AboutScreen(state)
                            }
                        }
                    }
                }
            }
        }
    }
}
