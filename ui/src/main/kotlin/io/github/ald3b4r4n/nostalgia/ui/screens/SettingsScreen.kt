package io.github.ald3b4r4n.nostalgia.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.core.ImageFilter
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.core.Language
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.components.ChoiceChips
import io.github.ald3b4r4n.nostalgia.ui.components.NostalgiaCard
import io.github.ald3b4r4n.nostalgia.ui.components.SectionTitle
import io.github.ald3b4r4n.nostalgia.ui.components.SwitchRow
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand
import io.github.ald3b4r4n.nostalgia.core.tr

@Composable
fun SettingsScreen(state: AppState) {
    val o by state.options.collectAsState()
    val filter by state.filter.collectAsState()
    val dark by state.dark.collectAsState()
    val auto by state.autoUpdate.collectAsState()
    val language by state.language.collectAsState()
    val desktop = state.platform.isDesktop
    Page {
        SectionTitle(tr("Imagem", "Imagen", "Image"))
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips(tr("Ampliação da imagem", "Ampliación de la imagen", "Image scaling"), ImageFilter.entries.map { it to it.label }, filter) { state.setFilter(it) }
            Text(
                filter.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            ChoiceChips(tr("Resolução da interface", "Resolución de la interfaz", "Interface resolution"), LaunchOptions.RESOLUTIONS.map { it to it.replace("x", " × ") }, o.resolution) { v ->
                state.updateOptions { it.copy(resolution = v) }
            }
            SwitchRow(tr("Tela larga", "Pantalla panorámica", "Widescreen"), tr("A interface ocupa a tela inteira, sem faixas pretas (16:9 e mais largas).", "La interfaz ocupa toda la pantalla, sin franjas negras (16:9 y más anchas).", "The interface fills the whole screen, with no black bars (16:9 and wider)."), o.widescreen) { v ->
                state.updateOptions { it.copy(widescreen = v) }
            }
            if (desktop) {
                SwitchRow(tr("Tela cheia", "Pantalla completa", "Fullscreen"), tr("Desligado, o jogo abre numa janela.", "Desactivado, el juego se abre en una ventana.", "When off, the game opens in a window."), o.fullscreen) { v -> state.updateOptions { it.copy(fullscreen = v) } }
            }
            SwitchRow(tr("Sincronia vertical (V-Sync)", "Sincronización vertical (V-Sync)", "Vertical sync (V-Sync)"), tr("Evita cortes na imagem; desligue para menor latência.", "Evita cortes en la imagen; desactívalo para menos latencia.", "Prevents tearing; turn off for lower latency."), o.vsync) { v ->
                state.updateOptions { it.copy(vsync = v) }
            }
            SwitchRow(tr("Mostrar FPS", "Mostrar FPS", "Show FPS"), tr("Quadros por segundo abaixo da barra superior.", "Fotogramas por segundo bajo la barra superior.", "Frames per second below the top bar."), o.showFps) { v -> state.updateOptions { it.copy(showFps = v) } }
            SwitchRow(tr("Sem som", "Sin sonido", "No sound"), tr("Inicia o jogo sem dispositivo de áudio.", "Inicia el juego sin dispositivo de audio.", "Starts the game with no audio device."), o.mute) { v -> state.updateOptions { it.copy(mute = v) } }
        }
        Text(
            tr("Zoom: roda do mouse ou pinça com dois dedos. Tamanho da barra, do painel e do texto (100% a 200%) ", "Zoom: rueda del ratón o pellizco con dos dedos. El tamaño de la barra, del panel y del texto (100% a 200%) ", "Zoom: mouse wheel or two-finger pinch. The size of the bar, panel and text (100% to 200%) ") +
                tr("ficam em Opções, dentro do jogo.", "está en Opciones, dentro del juego.", "is set in Options, inside the game."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SectionTitle(tr("Controles", "Controles", "Controls"))
        NostalgiaCard(Modifier.fillMaxWidth()) {
            val rows = if (desktop) {
                listOf(
                    tr("Clique esquerdo", "Clic izquierdo", "Left click") to tr("Selecionar; arrastar desenha a caixa de seleção", "Seleccionar; arrastrar dibuja el cuadro de selección", "Select; dragging draws the selection box"),
                    tr("Clique direito", "Clic derecho", "Right click") to tr("Dar ordens (mover, atacar, coletar)", "Dar órdenes (mover, atacar, recolectar)", "Give orders (move, attack, gather)"),
                    tr("Roda do mouse", "Rueda del ratón", "Mouse wheel") to tr("Zoom; Ctrl + roda: atalhos originais", "Zoom; Ctrl + rueda: atajos originales", "Zoom; Ctrl + wheel: original shortcuts"),
                    tr("Setas / bordas da tela", "Flechas / bordes de la pantalla", "Arrows / screen edges") to tr("Rolar o mapa", "Desplazar el mapa", "Scroll the map"),
                    tr("Enter", "Enter", "Enter") to tr("Chat e cheats", "Chat y trucos", "Chat and cheats"),
                    tr("Esc", "Esc", "Esc") to tr("Fecha menus e o chat", "Cierra los menús y el chat", "Closes menus and chat"),
                    tr("Botão Menu (barra superior)", "Botón Menú (barra superior)", "Menu button (top bar)") to tr("Salvar, carregar, opções e sair", "Guardar, cargar, opciones y salir", "Save, load, options and quit"),
                )
            } else {
                listOf(
                    tr("Toque", "Toque", "Tap") to tr("Clique: selecionar, botões, construir", "Clic: seleccionar, botones, construir", "Click: select, buttons, build"),
                    tr("Toque e segure", "Mantener pulsado", "Tap and hold") to tr("Clique direito: dar ordens (o celular vibra)", "Clic derecho: dar órdenes (el móvil vibra)", "Right click: give orders (the phone vibrates)"),
                    tr("Arrastar um dedo", "Arrastrar un dedo", "One-finger drag") to tr("Caixa de seleção; desenhar muralhas", "Cuadro de selección; dibujar murallas", "Selection box; draw walls"),
                    tr("Arrastar dois dedos", "Arrastrar dos dedos", "Two-finger drag") to tr("Rolar o mapa", "Desplazar el mapa", "Scroll the map"),
                    tr("Pinça", "Pellizco", "Pinch") to "Zoom",
                    tr("Voltar", "Atrás", "Back") to tr("Esc: fecha menus e o chat", "Esc: cierra los menús y el chat", "Esc: closes menus and chat"),
                    tr("Botão ⚜", "Botón ⚜", "⚜ button") to tr("Menu rápido: cheats, teclado e Esc", "Menú rápido: trucos, teclado y Esc", "Quick menu: cheats, keyboard and Esc"),
                    tr("Botão Menu (barra superior)", "Botón Menú (barra superior)", "Menu button (top bar)") to tr("Salvar, carregar, opções e sair", "Guardar, cargar, opciones y salir", "Save, load, options and quit"),
                    tr("Controle / handheld", "Mando / consola portátil", "Gamepad / handheld") to tr("Analógico move o cursor, A/B são os botões do mouse", "El analógico mueve el cursor, A/B son los botones del ratón", "Stick moves the cursor, A/B are the mouse buttons"),
                )
            }
            rows.forEachIndexed { i, (gesture, action) ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(gesture, style = MaterialTheme.typography.titleSmall, color = Brand.Gold, modifier = Modifier.weight(0.4f))
                    Spacer(Modifier.width(12.dp))
                    Text(action, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.6f))
                }
            }
        }

        SectionTitle(tr("Aplicativo", "Aplicación", "App"))
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips(tr("Idioma do launcher", "Idioma del launcher", "Launcher language"), Language.entries.map { it to it.label }, language) { state.setLanguage(it) }
            Text(
                tr("O jogo continua no idioma do seu CD.", "El juego sigue en el idioma de tu CD.", "The game stays in the language of your CD."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            SwitchRow(tr("Tema escuro", "Tema oscuro", "Dark theme"), null, dark) { state.setDark(it) }
            SwitchRow(tr("Procurar atualizações ao abrir", "Buscar actualizaciones al abrir", "Check for updates on startup"), tr("Consulta as releases do GitHub e avisa quando houver versão nova.", "Consulta las versiones de GitHub y avisa cuando haya una nueva.", "Checks GitHub releases and tells you when a new version is out."), auto) {
                state.setAutoUpdate(it)
            }
        }
        Column(Modifier.padding(bottom = 16.dp)) {}
    }
}
