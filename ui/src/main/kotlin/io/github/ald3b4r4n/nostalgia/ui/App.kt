package io.github.ald3b4r4n.nostalgia.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import io.github.ald3b4r4n.nostalgia.ui.components.LocalPlatform
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
    // Trocar o idioma recompõe tudo: os textos vêm de tr(), lido na composição.
    val language by state.language.collectAsState()
    CompositionLocalProvider(LocalPlatform provides state.platform) {
    key(language) {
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
            val fullSideBar = maxWidth >= 900.dp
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
                    if (wide) SideBar(state, screen, full = fullSideBar)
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
}
}

/** Barra lateral: o emblema com louros no topo e as seções, com a atual emoldurada em ouro. */
@Composable
private fun SideBar(state: AppState, screen: Screen, full: Boolean) {
    Column(
        Modifier.fillMaxHeight().width(if (full) 212.dp else 96.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFF0E1530), Color(0xFF090D1A))))
            .drawBehind {
                drawLine(Brand.Gold.copy(alpha = 0.35f), Offset(size.width - 1f, 0f), Offset(size.width - 1f, size.height), 1.5f)
            }
            .padding(horizontal = if (full) 14.dp else 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Emblem(if (full) 120.dp else 60.dp, laurel = true)
        if (full) {
            Spacer(Modifier.height(6.dp))
            Text("AGE OF NOSTALGIA", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), color = Brand.Gold)
        }
        Spacer(Modifier.height(18.dp))
        Screen.entries.forEach { s ->
            val selected = s == screen
            val shape = RoundedCornerShape(12.dp)
            val item = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(shape)
                .then(if (selected) Modifier.background(Brand.Gold.copy(alpha = 0.12f)).border(1.5.dp, Brand.gold, shape) else Modifier)
                .clickable { state.go(s) }
            val tint = if (selected) Brand.GoldLight else Color(0xFFB9B2A2)
            if (full) {
                Row(item.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(s.icon, null, tint = if (selected) Brand.Gold else tint)
                    Spacer(Modifier.width(14.dp))
                    Text(s.label, style = MaterialTheme.typography.titleSmall, color = tint)
                }
            } else {
                Column(item.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(s.icon, s.label, tint = if (selected) Brand.Gold else tint)
                    Text(s.label, style = MaterialTheme.typography.labelSmall, color = tint)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (full) {
            Text("v${state.platform.appVersion}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6E6A5E))
        }
    }
}
