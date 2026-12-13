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
import io.github.ald3b4r4n.nostalgia.core.tr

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
        SectionTitle(tr("Partida rápida", "Partida rápida", "Quick game"))
        Text(
            tr("Configure e comece direto no mapa, contra o computador. O menu completo do jogo (campanhas, ", "Configura y empieza directo en el mapa, contra la computadora. El menú completo del juego (campañas, ", "Set it up and start right on the map, against the computer. The full game menu (campaigns, ") +
                tr("multiplayer, editor) abre pelo botão Jogar da tela Início.", "multijugador, editor) se abre con el botón Jugar de la pantalla Inicio.", "multiplayer, editor) opens from the Play button on the Home screen."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips(tr("Mapa", "Mapa", "Map"), LaunchOptions.MAPS.map { it to it }, o.map) { v -> state.updateOptions { it.copy(map = v) } }
            ChoiceChips(tr("Tamanho", "Tamaño", "Size"), LaunchOptions.SIZES, o.size) { v -> state.updateOptions { it.copy(size = v) } }
            ChoiceChips(tr("Dificuldade", "Dificultad", "Difficulty"), LaunchOptions.DIFFICULTIES, o.difficulty) { v -> state.updateOptions { it.copy(difficulty = v) } }
            ChoiceChips(tr("Jogadores", "Jugadores", "Players"), (2..8).map { it to "$it" }, o.seats) { v -> state.updateOptions { it.copy(seats = v) } }
        }
        NostalgiaCard(Modifier.fillMaxWidth()) {
            ChoiceChips(tr("Recursos iniciais", "Recursos iniciales", "Starting resources"), LaunchOptions.RESOURCES, o.resources) { v -> state.updateOptions { it.copy(resources = v) } }
            ChoiceChips(tr("Idade inicial", "Edad inicial", "Starting age"), LaunchOptions.AGES, o.age) { v -> state.updateOptions { it.copy(age = v) } }
            ChoiceChips(tr("Mapa revelado", "Mapa revelado", "Reveal map"), LaunchOptions.REVEAL, o.reveal) { v -> state.updateOptions { it.copy(reveal = v) } }
            ChoiceChips(tr("População máxima", "Población máxima", "Population limit"), LaunchOptions.POPULATIONS.map { it to "$it" }, o.population) { v ->
                state.updateOptions { it.copy(population = v) }
            }
            SwitchRow(tr("Permitir cheats", "Permitir trucos", "Allow cheats"), tr("Libera os códigos da tela Cheats nesta partida.", "Habilita los códigos de la pantalla Trucos en esta partida.", "Enables the codes from the Cheats screen in this game."), o.cheats) { v ->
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
            Text(tr("Começar partida", "Empezar partida", "Start game"), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun CheatsScreen(state: AppState) {
    Page {
        SectionTitle(tr("Cheats", "Trucos", "Cheats"))
        Text(
            if (state.platform.isDesktop) {
                tr("Durante a partida, aperte F11 (ou Menu › Cheats) para abrir o painel. Ele muda o jogo na hora, ", "Durante la partida, pulsa F11 (o Menú › Trucos) para abrir el panel. Cambia el juego al instante, ", "During a game, press F11 (or Menu › Cheats) to open the panel. It changes the game instantly, ") +
                    tr("sem digitar códigos, e a partida continua correndo por trás.", "sin escribir códigos, y la partida sigue corriendo detrás.", "with no codes to type, and the game keeps running behind it.")
            } else {
                tr("Durante a partida, toque no botão dourado ⚜ e escolha “Painel de cheats” (ou Menu › Cheats). ", "Durante la partida, toca el botón dorado ⚜ y elige “Panel de trucos” (o Menú › Trucos). ", "During a game, tap the gold ⚜ button and choose “Cheat panel” (or Menu › Cheats). ") +
                    tr("Ele muda o jogo na hora, sem digitar códigos, e a partida continua correndo por trás.", "Cambia el juego al instante, sin escribir códigos, y la partida sigue corriendo detrás.", "It changes the game instantly, with no codes to type, and the game keeps running behind it.")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(tr("Chaves do painel", "Interruptores del panel", "Panel switches"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        CheatList(CheatPanel.switches)
        Text(tr("Ações do painel", "Acciones del panel", "Panel actions"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        CheatList(CheatPanel.actions)
        Text(
            tr("O painel funciona nas partidas contra o computador. Em partidas em rede, só os códigos clássicos, ", "El panel funciona en las partidas contra la computadora. En partidas en red, solo los códigos clásicos, ", "The panel works in games against the computer. In network games, only the classic codes, ") +
                tr("e só se o lobby permitir cheats. As chaves voltam a ficar desligadas ao carregar um jogo salvo.", "y solo si la sala permite trucos. Los interruptores se desactivan al cargar una partida guardada.", "and only if the lobby allows cheats. The switches go back to off when you load a saved game."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(tr("Códigos clássicos (chat)", "Códigos clásicos (chat)", "Classic codes (chat)"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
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
                        state.toast(tr("“${c.code}” copiado", "“${c.code}” copiado", "“${c.code}” copied"))
                    }) { Icon(Icons.Rounded.ContentCopy, tr("Copiar", "Copiar", "Copy")) }
                }
            }
        }
    }
}

/** O que o painel de cheats do jogo (F11) oferece, como aparece nele. */
private object CheatPanel {
    val switches get() = listOf(
        tr("Recursos infinitos", "Recursos infinitos", "Infinite resources") to tr("Construir, treinar e pesquisar não gastam nada.", "Construir, entrenar e investigar no cuesta nada.", "Building, training and research cost nothing."),
        tr("Modo deus (sem dano)", "Modo dios (sin daño)", "God mode (no damage)") to tr("Suas unidades e prédios não sofrem dano.", "Tus unidades y edificios no reciben daño.", "Your units and buildings take no damage."),
        tr("Golpe fatal", "Golpe mortal", "One-hit kill") to tr("Cada golpe ou flecha sua derruba o alvo.", "Cada golpe o flecha tuya derriba al objetivo.", "Every hit or arrow of yours brings the target down."),
        tr("Construção instantânea", "Construcción instantánea", "Instant build") to tr("A fundação já nasce pronta, sem precisar de aldeão.", "Los cimientos ya nacen terminados, sin necesidad de aldeanos.", "Foundations are finished at once, no villager needed."),
        tr("Treinar, pesquisar e coletar na hora", "Entrenar, investigar y recolectar al instante", "Instant training, research and gathering") to tr("Unidades, tecnologias e coleta num instante.", "Unidades, tecnologías y recolección en un instante.", "Units, technologies and gathering in an instant."),
        tr("Sem limite de população", "Sin límite de población", "No population limit") to tr("Sem casas e sem o teto de 200.", "Sin casas y sin el tope de 200.", "No houses and no 200 cap."),
        tr("Mapa revelado, sem névoa", "Mapa revelado, sin niebla", "Revealed map, no fog") to tr("Libera o mapa todo: explorado e à vista, inimigos inclusive.", "Revela todo el mapa: explorado y a la vista, enemigos incluidos.", "Reveals the whole map: explored and in sight, enemies included."),
        tr("Comandar animais", "Controlar animales", "Command animals") to tr("Controle os animais selvagens do mapa.", "Controla los animales salvajes del mapa.", "Control the map's wild animals."),
    )
    val actions get() = listOf(
        tr("+10.000 de cada recurso", "+10.000 de cada recurso", "+10,000 of each resource") to tr("Comida, madeira, ouro e pedra.", "Comida, madera, oro y piedra.", "Food, wood, gold and stone."),
        tr("Avançar de idade", "Avanzar de edad", "Advance age") to tr("Passa para a próxima idade na hora.", "Pasa a la siguiente edad al instante.", "Moves to the next age instantly."),
        tr("Pesquisar tudo", "Investigar todo", "Research everything") to tr("Todas as tecnologias disponíveis para a sua civilização.", "Todas las tecnologías disponibles para tu civilización.", "Every technology available to your civilization."),
        tr("Curar e consertar tudo", "Curar y reparar todo", "Heal and repair everything") to tr("Vida cheia para as suas unidades e prédios.", "Vida completa para tus unidades y edificios.", "Full health for your units and buildings."),
        tr("Ganhar um carro Cobra", "Conseguir un coche Cobra", "Get a Cobra car") to tr("O carro esportivo armado do original.", "El deportivo armado del original.", "The armed sports car from the original."),
        tr("Ganhar um Sabotador", "Conseguir un Saboteador", "Get a Saboteur") to tr("A unidade explosiva do original.", "La unidad explosiva del original.", "The explosive unit from the original."),
        tr("Destruir os inimigos", "Destruir a los enemigos", "Destroy the enemies") to tr("Todos os jogadores que não são seus aliados.", "Todos los jugadores que no son tus aliados.", "Every player who is not your ally."),
        tr("Vencer a partida", "Ganar la partida", "Win the game") to tr("Vitória imediata.", "Victoria inmediata.", "Instant victory."),
        tr("Adicionar tropas (x1, x5, x10, x20)", "Añadir tropas (x1, x5, x10, x20)", "Add troops (x1, x5, x10, x20)") to
            tr("Na linha de baixo do painel. Toque no número para escolher a quantidade e em Adicionar: chega essa quantidade de cada soldado que você já pode treinar, saindo do quartel, da estrebaria e dos outros.", "En la fila de abajo del panel. Toca el número para elegir la cantidad y luego Adicionar: llega esa cantidad de cada soldado que ya puedes entrenar, saliendo del cuartel, el establo y los demás.", "On the panel's bottom row. Tap the number to pick the amount, then Adicionar: that many of each soldier you can already train arrive, from the barracks, the stable and the others."),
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
            SectionTitle(tr("Jogos salvos", "Partidas guardadas", "Saved games"), Modifier.weight(1f))
            if (state.platform.canOpenFolders) {
                IconButton(onClick = { mgr.saveDir.mkdirs(); state.platform.openFolder(mgr.saveDir) }) {
                    Icon(Icons.Rounded.FolderOpen, tr("Abrir pasta", "Abrir carpeta", "Open folder"))
                }
            }
        }
        Text(
            tr("Salve no jogo pelo botão Menu › Salvar. Aqui você continua de onde parou e cria save states: cópias ", "Guarda en el juego con el botón Menú › Guardar. Aquí continúas donde lo dejaste y creas save states: copias ", "Save in the game with Menu › Save. Here you pick up where you left off and create save states: copies ") +
                tr("do momento que você pode restaurar depois, mesmo que o save seja sobrescrito.", "del momento que puedes restaurar después, aunque la partida se sobrescriba.", "of the moment that you can restore later, even if the save is overwritten."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (saves.isEmpty()) {
            Empty(Icons.Rounded.Save, tr("Nenhum jogo salvo ainda", "Todavía no hay partidas guardadas", "No saved games yet"))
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
                                (if (s.isRecording) tr("Gravação · ", "Grabación · ", "Recording · ") else "") + "${Format.date(s.modified)} · ${Format.bytes(s.size)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { state.load(s.file.absolutePath) }) {
                            Icon(Icons.Rounded.PlayArrow, if (s.isRecording) tr("Assistir", "Ver", "Watch") else tr("Carregar", "Cargar", "Load"), tint = MaterialTheme.colorScheme.primary)
                        }
                        if (!s.isRecording) {
                            IconButton(onClick = {
                                mgr.snapshot(s)
                                state.savesChanged()
                                state.toast(tr("Save state criado", "Save state creado", "Save state created"))
                            }) { Icon(Icons.Rounded.Bookmark, tr("Criar save state", "Crear save state", "Create save state")) }
                        }
                        IconButton(onClick = { mgr.delete(s.file); state.savesChanged() }) {
                            Icon(Icons.Rounded.DeleteOutline, tr("Excluir", "Eliminar", "Delete"))
                        }
                    }
                }
            }
        }
        SectionTitle(tr("Save states", "Save states", "Save states"))
        if (snaps.isEmpty()) {
            Empty(Icons.Rounded.Inventory2, tr("Toque no marcador de um save para guardar um save state", "Toca el marcador de una partida para guardar un save state", "Tap a save's bookmark to keep a save state"))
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
                            state.toast(tr("Restaurado como “${f.nameWithoutExtension}”", "Restaurado como “${f.nameWithoutExtension}”", "Restored as “${f.nameWithoutExtension}”"))
                        }) { Icon(Icons.Rounded.Restore, tr("Restaurar", "Restaurar", "Restore"), tint = MaterialTheme.colorScheme.primary) }
                        IconButton(onClick = { mgr.delete(s.file); state.savesChanged() }) {
                            Icon(Icons.Rounded.DeleteOutline, tr("Excluir", "Eliminar", "Delete"))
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
