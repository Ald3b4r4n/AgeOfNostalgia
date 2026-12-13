package io.github.ald3b4r4n.nostalgia.desktop

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.NostalgiaApp
import java.awt.Dimension
import java.awt.Frame

fun main(args: Array<String>) {
    val i = args.indexOf("--import")
    if (i >= 0) {
        val source = java.io.File(args.getOrElse(i + 1) { "" })
        val platform = DesktopPlatform { null }
        var last = ""
        val watcher = Thread {
            while (true) {
                val line = (platform.dataState.value as? io.github.ald3b4r4n.nostalgia.ui.DataState.Working)
                    ?.let { "${it.title}: ${it.detail}" }
                if (line != null && line != last) { println(line); last = line }
                try { Thread.sleep(500) } catch (_: InterruptedException) { break }
            }
        }.apply { isDaemon = true; start() }
        val result = platform.importBlocking(source)
        watcher.interrupt()
        println(result)
        kotlin.system.exitProcess(if (result is io.github.ald3b4r4n.nostalgia.ui.DataState.Ready) 0 else 1)
    }
    launcher()
}

private fun launcher() = application {
    var frame: Frame? = null
    val platform = remember { DesktopPlatform { frame } }
    val windowState = rememberWindowState(size = DpSize(1180.dp, 780.dp), position = WindowPosition.PlatformDefault)
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "Age of Nostalgia",
        icon = painterResource("nostalgia.png"),
    ) {
        frame = window
        window.minimumSize = Dimension(420, 560)
        val scope = rememberCoroutineScope()
        val state = remember { AppState(platform, scope) }
        NostalgiaApp(state)
    }
}
