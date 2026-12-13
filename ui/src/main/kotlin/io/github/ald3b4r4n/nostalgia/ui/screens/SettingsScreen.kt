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
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.components.ChoiceChips
import io.github.ald3b4r4n.nostalgia.ui.components.NostalgiaCard
import io.github.ald3b4r4n.nostalgia.ui.components.SectionTitle
import io.github.ald3b4r4n.nostalgia.ui.components.SwitchRow
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand

@Composable
fun SettingsScreen(state: AppState) {
    val o by state.options.collectAsState()
    val filter by state.filter.collectAsState()
    val dark by state.dark.collectAsState()
    val auto by state.autoUpdate.collectAsState()
    val desktop = state.platform.isDesktop
    Page {
        SectionTitle("Imagem")
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips("Filtro dos gráficos no zoom", ImageFilter.entries.map { it to it.label }, filter) { state.setFilter(it) }
            Text(
                filter.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            ChoiceChips("Resolução da interface", LaunchOptions.RESOLUTIONS.map { it to it.replace("x", " × ") }, o.resolution) { v ->
                state.updateOptions { it.copy(resolution = v) }
            }
            SwitchRow("Tela larga", "A interface ocupa a tela inteira, sem faixas pretas (16:9 e mais largas).", o.widescreen) { v ->
                state.updateOptions { it.copy(widescreen = v) }
            }
            if (desktop) {
                SwitchRow("Tela cheia", "Desligado, o jogo abre numa janela.", o.fullscreen) { v -> state.updateOptions { it.copy(fullscreen = v) } }
            }
            SwitchRow("Sincronia vertical (V-Sync)", "Evita cortes na imagem; desligue para menor latência.", o.vsync) { v ->
                state.updateOptions { it.copy(vsync = v) }
            }
            SwitchRow("Mostrar FPS", "Quadros por segundo abaixo da barra superior.", o.showFps) { v -> state.updateOptions { it.copy(showFps = v) } }
            SwitchRow("Sem som", "Inicia o jogo sem dispositivo de áudio.", o.mute) { v -> state.updateOptions { it.copy(mute = v) } }
        }
        Text(
            "Zoom: roda do mouse ou pinça com dois dedos. Tamanho da barra, do painel e do texto (100% a 200%) " +
                "ficam em Opções, dentro do jogo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SectionTitle("Controles")
        NostalgiaCard(Modifier.fillMaxWidth()) {
            val rows = if (desktop) {
                listOf(
                    "Clique esquerdo" to "Selecionar; arrastar desenha a caixa de seleção",
                    "Clique direito" to "Dar ordens (mover, atacar, coletar)",
                    "Roda do mouse" to "Zoom; Ctrl + roda: atalhos originais",
                    "Setas / bordas da tela" to "Rolar o mapa",
                    "Enter" to "Chat e cheats",
                    "Esc" to "Fecha menus e o chat",
                    "Botão Menu (barra superior)" to "Salvar, carregar, opções e sair",
                )
            } else {
                listOf(
                    "Toque" to "Clique: selecionar, botões, construir",
                    "Toque e segure" to "Clique direito: dar ordens (o celular vibra)",
                    "Arrastar um dedo" to "Caixa de seleção; desenhar muralhas",
                    "Arrastar dois dedos" to "Rolar o mapa",
                    "Pinça" to "Zoom",
                    "Voltar" to "Esc: fecha menus e o chat",
                    "Botão ⚜" to "Menu rápido: cheats, teclado e Esc",
                    "Botão Menu (barra superior)" to "Salvar, carregar, opções e sair",
                    "Controle / handheld" to "Analógico move o cursor, A/B são os botões do mouse",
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

        SectionTitle("Aplicativo")
        NostalgiaCard(Modifier.fillMaxWidth()) {
            SwitchRow("Tema escuro", null, dark) { state.setDark(it) }
            SwitchRow("Procurar atualizações ao abrir", "Consulta as releases do GitHub e avisa quando houver versão nova.", auto) {
                state.setAutoUpdate(it)
            }
        }
        Column(Modifier.padding(bottom = 16.dp)) {}
    }
}
