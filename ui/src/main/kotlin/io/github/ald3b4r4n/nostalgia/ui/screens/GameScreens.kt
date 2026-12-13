package io.github.ald3b4r4n.nostalgia.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.core.Cheats
import io.github.ald3b4r4n.nostalgia.core.Format
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.components.ChoiceChips
import io.github.ald3b4r4n.nostalgia.ui.components.IconBadge
import io.github.ald3b4r4n.nostalgia.ui.components.NostalgiaCard
import io.github.ald3b4r4n.nostalgia.ui.components.SectionTitle
import io.github.ald3b4r4n.nostalgia.ui.components.SwitchRow
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand

/** Página rolável com largura máxima confortável no PC. */
@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 860.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun QuickGameScreen(state: AppState) {
    val o by state.options.collectAsState()
    Page {
        SectionTitle("Partida rápida")
        Text(
            "Configure e comece direto no mapa, contra o computador. O menu completo do jogo (campanhas, " +
                "multiplayer, editor) abre pelo botão Jogar da tela Início.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips("Mapa", LaunchOptions.MAPS.map { it to it }, o.map) { v -> state.updateOptions { it.copy(map = v) } }
            ChoiceChips("Tamanho", LaunchOptions.SIZES, o.size) { v -> state.updateOptions { it.copy(size = v) } }
            ChoiceChips("Dificuldade", LaunchOptions.DIFFICULTIES, o.difficulty) { v -> state.updateOptions { it.copy(difficulty = v) } }
            ChoiceChips("Jogadores", (2..8).map { it to "$it" }, o.seats) { v -> state.updateOptions { it.copy(seats = v) } }
        }
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips("Recursos iniciais", LaunchOptions.RESOURCES, o.resources) { v -> state.updateOptions { it.copy(resources = v) } }
            ChoiceChips("Idade inicial", LaunchOptions.AGES, o.age) { v -> state.updateOptions { it.copy(age = v) } }
            ChoiceChips("Mapa revelado", LaunchOptions.REVEAL, o.reveal) { v -> state.updateOptions { it.copy(reveal = v) } }
            ChoiceChips("População máxima", LaunchOptions.POPULATIONS.map { it to "$it" }, o.population) { v ->
                state.updateOptions { it.copy(population = v) }
            }
            SwitchRow("Permitir cheats", "Libera os códigos da tela Cheats nesta partida.", o.cheats) { v ->
                state.updateOptions { it.copy(cheats = v) }
            }
        }
        Button(
            onClick = { state.playQuick() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand.Gold, contentColor = Color(0xFF2A1C00)),
        ) {
            Icon(Icons.Rounded.Bolt, null)
            Spacer(Modifier.width(8.dp))
            Text("Começar partida", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun CheatsScreen(state: AppState) {
    Page {
        SectionTitle("Cheats")
        Text(
            if (state.platform.isDesktop) {
                "Durante a partida, aperte F11 (ou Menu › Cheats) para abrir o painel. Ele muda o jogo na hora, " +
                    "sem digitar códigos, e a partida continua correndo por trás."
            } else {
                "Durante a partida, toque no botão dourado ⚜ e escolha “Painel de cheats” (ou Menu › Cheats). " +
                    "Ele muda o jogo na hora, sem digitar códigos, e a partida continua correndo por trás."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("Chaves do painel", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        CheatList(CheatPanel.switches)
        Text("Ações do painel", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        CheatList(CheatPanel.actions)
        Text(
            "O painel funciona nas partidas contra o computador. Em partidas em rede, só os códigos clássicos, " +
                "e só se o lobby permitir cheats. As chaves voltam a ficar desligadas ao carregar um jogo salvo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("Códigos clássicos (chat)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        NostalgiaCard(Modifier.fillMaxWidth()) {
            Cheats.all.forEachIndexed { i, c ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleSmall)
                        Text(c.code, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace, color = Brand.Gold)
                    }
                    IconButton(onClick = {
                        state.platform.copyText(c.code)
                        state.toast("“${c.code}” copiado")
                    }) { Icon(Icons.Rounded.ContentCopy, "Copiar") }
                }
            }
        }
    }
}

/** O que o painel de cheats do jogo (F11) oferece, como aparece nele. */
private object CheatPanel {
    val switches = listOf(
        "Recursos infinitos" to "Construir, treinar e pesquisar não gastam nada.",
        "Modo deus (sem dano)" to "Suas unidades e prédios não sofrem dano.",
        "Golpe fatal" to "Cada golpe ou flecha sua derruba o alvo.",
        "Construção instantânea" to "A fundação já nasce pronta, sem precisar de aldeão.",
        "Treinar, pesquisar e coletar na hora" to "Unidades, tecnologias e coleta num instante.",
        "Sem limite de população" to "Sem casas e sem o teto de 200.",
        "Mapa revelado, sem névoa" to "Libera o mapa todo: explorado e à vista, inimigos inclusive.",
        "Comandar animais" to "Controle os animais selvagens do mapa.",
    )
    val actions = listOf(
        "+10.000 de cada recurso" to "Comida, madeira, ouro e pedra.",
        "Avançar de idade" to "Passa para a próxima idade na hora.",
        "Pesquisar tudo" to "Todas as tecnologias disponíveis para a sua civilização.",
        "Curar e consertar tudo" to "Vida cheia para as suas unidades e prédios.",
        "Ganhar um carro Cobra" to "O carro esportivo armado do original.",
        "Ganhar um Sabotador" to "A unidade explosiva do original.",
        "Destruir os inimigos" to "Todos os jogadores que não são seus aliados.",
        "Vencer a partida" to "Vitória imediata.",
        "Adicionar tropas (x1, x5, x10, x20)" to
            "Na linha de baixo do painel. Toque no número para escolher a quantidade e em Adicionar: chega essa quantidade de cada soldado que você já pode treinar, saindo do quartel, da estrebaria e dos outros.",
    )
}

@Composable
private fun CheatList(items: List<Pair<String, String>>) {
    NostalgiaCard(Modifier.fillMaxWidth()) {
        items.forEachIndexed { i, (title, text) ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SavesScreen(state: AppState) {
    val version by state.savesVersion.collectAsState()
    val mgr = state.platform.saves
    val saves = remember(version) { mgr.saves() }
    val snaps = remember(version) { mgr.snapshots() }
    Page {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Jogos salvos", Modifier.weight(1f))
            if (state.platform.canOpenFolders) {
                IconButton(onClick = { mgr.saveDir.mkdirs(); state.platform.openFolder(mgr.saveDir) }) {
                    Icon(Icons.Rounded.FolderOpen, "Abrir pasta")
                }
            }
        }
        Text(
            "Salve no jogo pelo botão Menu › Salvar. Aqui você continua de onde parou e cria save states: cópias " +
                "do momento que você pode restaurar depois, mesmo que o save seja sobrescrito.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (saves.isEmpty()) {
            Empty(Icons.Rounded.Save, "Nenhum jogo salvo ainda")
        } else {
            NostalgiaCard(Modifier.fillMaxWidth()) {
                saves.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(if (s.isRecording) Icons.Rounded.Movie else Icons.Rounded.Save, size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                (if (s.isRecording) "Gravação · " else "") + "${Format.date(s.modified)} · ${Format.bytes(s.size)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { state.load(s.file.absolutePath) }) {
                            Icon(Icons.Rounded.PlayArrow, if (s.isRecording) "Assistir" else "Carregar", tint = MaterialTheme.colorScheme.primary)
                        }
                        if (!s.isRecording) {
                            IconButton(onClick = {
                                mgr.snapshot(s)
                                state.savesChanged()
                                state.toast("Save state criado")
                            }) { Icon(Icons.Rounded.Bookmark, "Criar save state") }
                        }
                        IconButton(onClick = { mgr.delete(s.file); state.savesChanged() }) {
                            Icon(Icons.Rounded.DeleteOutline, "Excluir")
                        }
                    }
                }
            }
        }
        SectionTitle("Save states")
        if (snaps.isEmpty()) {
            Empty(Icons.Rounded.Inventory2, "Toque no marcador de um save para guardar um save state")
        } else {
            NostalgiaCard(Modifier.fillMaxWidth()) {
                snaps.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Bookmark, Brand.Gold, size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.original.substringBeforeLast('.'), style = MaterialTheme.typography.titleSmall)
                            Text("${Format.date(s.taken)} · ${Format.bytes(s.size)}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            val f = mgr.restore(s)
                            state.savesChanged()
                            state.toast("Restaurado como “${f.nameWithoutExtension}”")
                        }) { Icon(Icons.Rounded.Restore, "Restaurar", tint = MaterialTheme.colorScheme.primary) }
                        IconButton(onClick = { mgr.delete(s.file); state.savesChanged() }) {
                            Icon(Icons.Rounded.DeleteOutline, "Excluir")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Empty(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    NostalgiaCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp).clickable(enabled = false) {}, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Suppress("unused")
private val corner = RoundedCornerShape(12.dp)
