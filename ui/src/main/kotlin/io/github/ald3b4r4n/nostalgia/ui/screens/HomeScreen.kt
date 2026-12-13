package io.github.ald3b4r4n.nostalgia.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import io.github.ald3b4r4n.nostalgia.ui.components.GoldButton
import io.github.ald3b4r4n.nostalgia.ui.components.GoldMedallion
import io.github.ald3b4r4n.nostalgia.ui.components.QuickPlayTile
import io.github.ald3b4r4n.nostalgia.ui.components.rememberArt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.core.Format
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.DataState
import io.github.ald3b4r4n.nostalgia.ui.Screen
import io.github.ald3b4r4n.nostalgia.ui.Updater
import io.github.ald3b4r4n.nostalgia.ui.components.Emblem
import io.github.ald3b4r4n.nostalgia.ui.components.GoldProgressBar
import io.github.ald3b4r4n.nostalgia.ui.components.IconBadge
import io.github.ald3b4r4n.nostalgia.ui.components.NostalgiaCard
import io.github.ald3b4r4n.nostalgia.ui.components.SectionTitle
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand
import io.github.ald3b4r4n.nostalgia.core.tr

@Composable
fun HomeScreen(state: AppState, wide: Boolean) {
    val data by state.platform.dataState.collectAsState()
    val update by state.updater.state.collectAsState()
    val savesVersion by state.savesVersion.collectAsState()
    val lastSave = remember(savesVersion, data) { state.platform.saves.saves().firstOrNull { !it.isRecording } }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 980.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Hero(state, data is DataState.Ready, wide)

            if (update is Updater.State.Available) {
                NostalgiaCard(Modifier.fillMaxWidth().clickable { state.go(Screen.ABOUT) }, highlight = true) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.NewReleases)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("Nova versão ${(update as Updater.State.Available).release.version}", "Nueva versión ${(update as Updater.State.Available).release.version}", "New version ${(update as Updater.State.Available).release.version}"), style = MaterialTheme.typography.titleMedium)
                            Text(tr("Toque para ver e instalar", "Toca para ver e instalar", "Tap to view and install"), style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
                    }
                }
            }

            if (data is DataState.Ready && lastSave != null) {
                NostalgiaCard(Modifier.fillMaxWidth().clickable { state.load(lastSave.file.absolutePath) }) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.History, Brand.Gold)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("Continuar: ${lastSave.name}", "Continuar: ${lastSave.name}", "Continue: ${lastSave.name}"), style = MaterialTheme.typography.titleMedium)
                            Text(tr("Salvo em ${Format.date(lastSave.modified)}", "Guardada el ${Format.date(lastSave.modified)}", "Saved on ${Format.date(lastSave.modified)}"), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            SectionTitle(tr("Seu jogo", "Tu juego", "Your game"))
            DataCard(state, data)

            SectionTitle(tr("Como funciona", "Cómo funciona", "How it works"))
            Tips(wide)
        }
    }
}

@Composable
private fun Hero(state: AppState, ready: Boolean, wide: Boolean) {
    val options by state.options.collectAsState()
    val art = rememberArt("art/hero.jpg")
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth().heightIn(min = if (wide) 300.dp else 260.dp).clip(shape)
            .background(Brand.hero).border(1.5.dp, Brand.gold, shape),
    ) {
        if (art != null) {
            Image(art, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd)
        }
        // Escurece o lado do título para o texto ler bem sobre a ilustração.
        Box(
            Modifier.matchParentSize().background(
                if (wide) {
                    Brush.horizontalGradient(0f to Brand.Night.copy(alpha = 0.92f), 0.55f to Brand.Night.copy(alpha = 0.45f), 1f to Color.Transparent)
                } else {
                    Brush.verticalGradient(0f to Brand.Night.copy(alpha = 0.35f), 1f to Brand.Night.copy(alpha = 0.95f))
                },
            ),
        )
        Column(
            Modifier.fillMaxWidth().padding(if (wide) 32.dp else 20.dp),
            horizontalAlignment = if (wide) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            // No celular o emblema vai acima do título, que assim cabe numa
            // linha só; na tela larga, ao lado.
            val title: @Composable () -> Unit = {
                Column(horizontalAlignment = if (wide) Alignment.Start else Alignment.CenterHorizontally) {
                    Text(
                        "AGE OF",
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 6.sp, brush = Brand.gold),
                    )
                    Text(
                        "NOSTALGIA",
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.displaySmall.copy(
                            brush = Brush.verticalGradient(listOf(Brand.GoldLight, Brand.Gold, Brand.GoldDark)),
                            letterSpacing = 2.sp,
                            fontSize = if (wide) 44.sp else 36.sp,
                            shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 3f), 6f),
                        ),
                    )
                }
            }
            if (wide) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Emblem(112.dp, laurel = true)
                    Spacer(Modifier.width(14.dp))
                    title()
                }
            } else {
                Emblem(84.dp, laurel = true)
                Spacer(Modifier.height(6.dp))
                title()
            }
            Spacer(Modifier.height(8.dp))
            Text(
                tr("A Era dos Reis de 1999, no celular e no PC", "La Era de los Reyes de 1999, en el móvil y en el PC", "The 1999 Age of Kings, on your phone and PC"),
                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                color = Color.White.copy(alpha = 0.88f),
            )
            Spacer(Modifier.height(22.dp))
            val diff = LaunchOptions.DIFFICULTIES.firstOrNull { it.first == options.difficulty }?.second ?: ""
            val play: @Composable (Modifier) -> Unit = { m ->
                GoldButton(tr("Jogar", "Jugar", "Play"), onClick = { state.playMenu() }, modifier = m, enabled = ready,
                    icon = Icons.Rounded.PlayArrow, subtitle = tr("Menu do jogo: campanhas, escaramuça e saves", "Menú del juego: campañas, escaramuza y partidas guardadas", "Game menu: campaigns, skirmish and saves"))
            }
            val quick: @Composable (Modifier) -> Unit = { m ->
                QuickPlayTile(tr("Partida rápida", "Partida rápida", "Quick game"), tr("${options.map} · $diff · direto no mapa", "${options.map} · $diff · directo al mapa", "${options.map} · $diff · straight to the map"), onClick = { state.playQuick() },
                    modifier = m, enabled = ready, icon = Icons.Rounded.Bolt)
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    play(Modifier)
                    quick(Modifier)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    play(Modifier.fillMaxWidth())
                    quick(Modifier.fillMaxWidth())
                }
            }
            if (!ready) {
                Spacer(Modifier.height(10.dp))
                Text(tr("Prepare os dados do jogo abaixo para começar.", "Prepara los datos del juego abajo para empezar.", "Prepare the game data below to start."), color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun DataCard(state: AppState, data: DataState) {
    var confirmRemove by remember { mutableStateOf(false) }
    val castle = rememberArt("art/hero.jpg")
    NostalgiaCard(Modifier.fillMaxWidth().animateContentSize(), highlight = data is DataState.Working) {
      Box {
        if (data is DataState.Ready && castle != null) {
            Image(castle, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd)
            Box(Modifier.matchParentSize().background(
                Brush.horizontalGradient(0f to Brand.Night.copy(alpha = 0.95f), 0.6f to Brand.Night.copy(alpha = 0.7f), 1f to Brand.Night.copy(alpha = 0.25f)),
            ))
        }
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (data) {
                DataState.Missing -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Album)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(tr("Traga o CD do Age of Kings (1999)", "Trae el CD de Age of Kings (1999)", "Bring your Age of Kings CD (1999)"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr("Escolha a imagem do seu CD original (.iso, .bin, .b6i, .img, .mdf). O launcher extrai e ", "Elige la imagen de tu CD original (.iso, .bin, .b6i, .img, .mdf). El launcher extrae y ", "Pick the image of your original CD (.iso, .bin, .b6i, .img, .mdf). The launcher extracts and ") +
                                    tr("prepara tudo sozinho, sem instalar mais nada. Nenhum arquivo do jogo sai do seu aparelho.", "prepara todo solo, sin instalar nada más. Ningún archivo del juego sale de tu dispositivo.", "prepares everything by itself, with nothing else to install. No game file leaves your device."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    ImportButtons(state)
                }
                is DataState.Working -> {
                    Text(data.title, style = MaterialTheme.typography.titleMedium)
                    GoldProgressBar(data.progress ?: 0f, indeterminate = data.progress == null)
                    Text(data.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { state.platform.cancelImport() }) { Text(tr("Cancelar", "Cancelar", "Cancel")) }
                }
                is DataState.Ready -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.CheckCircle, Brand.Green)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("Pronto para jogar", "Listo para jugar", "Ready to play"), style = MaterialTheme.typography.titleMedium,
                                color = if (castle != null) Brand.GoldLight else Color.Unspecified)
                            Text("${Format.bytes(data.sizeBytes)} · ${data.location}", style = MaterialTheme.typography.bodySmall,
                                color = if (castle != null) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.platform.canOpenFolders) {
                            OutlinedButton(onClick = { state.platform.openFolder(java.io.File(data.location)) }) {
                                Icon(Icons.Rounded.FolderOpen, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Abrir pasta", "Abrir carpeta", "Open folder"))
                            }
                        }
                        TextButton(onClick = { confirmRemove = true }) {
                            Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Remover dados", "Quitar datos", "Remove data"))
                        }
                    }
                }
                is DataState.Failed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.ErrorOutline, MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(tr("Não foi possível preparar o jogo", "No se pudo preparar el juego", "Could not prepare the game"), style = MaterialTheme.typography.titleMedium)
                            Text(data.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (!data.log.isNullOrBlank()) {
                        Text(
                            data.log.lines().takeLast(12).joinToString("\n"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp),
                        )
                    }
                    ImportButtons(state)
                }
            }
        }
      }
    }
    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(tr("Remover os dados do jogo?", "¿Quitar los datos del juego?", "Remove the game data?")) },
            text = { Text(tr("Os arquivos preparados serão apagados deste aparelho. Seus jogos salvos são mantidos. Para jogar de novo, importe o CD outra vez.", "Los archivos preparados se borrarán de este dispositivo. Tus partidas guardadas se conservan. Para volver a jugar, importa el CD otra vez.", "The prepared files will be deleted from this device. Your saved games are kept. To play again, import the CD once more.")) },
            confirmButton = {
                Button(onClick = { confirmRemove = false; state.platform.removeGameData() }) { Text(tr("Remover", "Quitar", "Remove")) }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text(tr("Cancelar", "Cancelar", "Cancel")) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImportButtons(state: AppState) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.platform.importSources.forEachIndexed { i, src ->
            if (i == 0) {
                Button(onClick = { state.platform.startImport(src.id) }) {
                    Icon(Icons.Rounded.Album, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(src.title)
                }
            } else {
                OutlinedButton(onClick = { state.platform.startImport(src.id) }) {
                    Icon(Icons.Rounded.FolderOpen, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(src.title)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tips(wide: Boolean) {
    val tips = listOf(
        Triple(Icons.Rounded.Album, tr("1 · Importe o seu CD", "1 · Importa tu CD", "1 · Import your CD"), tr("Imagem .iso, .bin, .b6i ou a pasta do CD. Só o Age of Kings original de 1999.", "Imagen .iso, .bin, .b6i o la carpeta del CD. Solo el Age of Kings original de 1999.", "An .iso, .bin or .b6i image or the CD folder. Only the original 1999 Age of Kings.")),
        Triple(Icons.Rounded.Explore, tr("2 · O launcher prepara", "2 · El launcher lo prepara", "2 · The launcher prepares it"), tr("Extrai os arquivos, descompacta o EMPIRES2.CAB e converte as regras do jogo.", "Extrae los archivos, descomprime EMPIRES2.CAB y convierte las reglas del juego.", "Extracts the files, unpacks EMPIRES2.CAB and converts the game rules.")),
        Triple(Icons.Rounded.Shield, tr("3 · Jogue", "3 · Juega", "3 · Play"), tr("Campanhas, mapas aleatórios, rede local, editor de cenários, painel de cheats e saves.", "Campañas, mapas aleatorios, red local, editor de escenarios, panel de trucos y partidas guardadas.", "Campaigns, random maps, LAN, scenario editor, cheat panel and saves.")),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), maxItemsInEachRow = if (wide) 3 else 1) {
        tips.forEach { (icon, title, text) ->
            NostalgiaCard(Modifier.weight(1f).fillMaxWidth()) {
                if (wide) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        GoldMedallion(icon, 84.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, color = Brand.Gold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center)
                    }
                } else {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        GoldMedallion(icon, 60.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = Brand.Gold)
                            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
