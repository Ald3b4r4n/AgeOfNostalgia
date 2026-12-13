package io.github.ald3b4r4n.nostalgia.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
                            Text("Nova versão ${(update as Updater.State.Available).release.version}", style = MaterialTheme.typography.titleMedium)
                            Text("Toque para ver e instalar", style = MaterialTheme.typography.bodySmall)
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
                            Text("Continuar: ${lastSave.name}", style = MaterialTheme.typography.titleMedium)
                            Text("Salvo em ${Format.date(lastSave.modified)}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            SectionTitle("Seu jogo")
            DataCard(state, data)

            SectionTitle("Como funciona")
            Tips(wide)
        }
    }
}

@Composable
private fun Hero(state: AppState, ready: Boolean, wide: Boolean) {
    val options by state.options.collectAsState()
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brand.hero),
    ) {
        Column(Modifier.fillMaxWidth().padding(if (wide) 32.dp else 22.dp), horizontalAlignment = if (wide) Alignment.Start else Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Emblem(if (wide) 96.dp else 76.dp)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Age of Nostalgia", style = MaterialTheme.typography.headlineLarge, color = Brand.GoldLight)
                    Text(
                        "A Era dos Reis de 1999, no celular e no PC",
                        style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { state.playMenu() },
                    enabled = ready,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.Gold, contentColor = Color(0xFF2A1C00)),
                    contentPadding = ButtonDefaults.ContentPadding,
                    modifier = Modifier.heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Jogar", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(
                    onClick = { state.playQuick() },
                    enabled = ready,
                    modifier = Modifier.heightIn(min = 52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.GoldLight),
                ) {
                    Icon(Icons.Rounded.Bolt, null)
                    Spacer(Modifier.width(8.dp))
                    val map = options.map
                    val diff = LaunchOptions.DIFFICULTIES.firstOrNull { it.first == options.difficulty }?.second ?: ""
                    Text("Partida rápida · $map · $diff")
                }
            }
            if (!ready) {
                Spacer(Modifier.height(10.dp))
                Text("Prepare os dados do jogo abaixo para começar.", color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun DataCard(state: AppState, data: DataState) {
    var confirmRemove by remember { mutableStateOf(false) }
    NostalgiaCard(Modifier.fillMaxWidth().animateContentSize(), highlight = data is DataState.Working) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (data) {
                DataState.Missing -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Album)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Traga o CD do Age of Kings (1999)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Escolha a imagem do seu CD original (.iso, .bin, .b6i, .img, .mdf). O launcher extrai e " +
                                    "prepara tudo sozinho, sem instalar mais nada. Nenhum arquivo do jogo sai do seu aparelho.",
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
                    TextButton(onClick = { state.platform.cancelImport() }) { Text("Cancelar") }
                }
                is DataState.Ready -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.CheckCircle, Brand.Green)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Pronto para jogar", style = MaterialTheme.typography.titleMedium)
                            Text("${Format.bytes(data.sizeBytes)} · ${data.location}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.platform.canOpenFolders) {
                            OutlinedButton(onClick = { state.platform.openFolder(java.io.File(data.location)) }) {
                                Icon(Icons.Rounded.FolderOpen, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Abrir pasta")
                            }
                        }
                        TextButton(onClick = { confirmRemove = true }) {
                            Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Remover dados")
                        }
                    }
                }
                is DataState.Failed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.ErrorOutline, MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Não foi possível preparar o jogo", style = MaterialTheme.typography.titleMedium)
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
    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text("Remover os dados do jogo?") },
            text = { Text("Os arquivos preparados serão apagados deste aparelho. Seus jogos salvos são mantidos. Para jogar de novo, importe o CD outra vez.") },
            confirmButton = {
                Button(onClick = { confirmRemove = false; state.platform.removeGameData() }) { Text("Remover") }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("Cancelar") } },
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
        Triple("1", "Importe o seu CD", "Imagem .iso, .bin, .b6i ou a pasta do CD. Só o Age of Kings original de 1999."),
        Triple("2", "O launcher prepara", "Extrai os arquivos, descompacta o EMPIRES2.CAB e converte as regras do jogo."),
        Triple("3", "Jogue", "Campanhas, mapas aleatórios, multiplayer em rede local, editor de cenários, cheats e saves."),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), maxItemsInEachRow = if (wide) 3 else 1) {
        tips.forEach { (n, title, text) ->
            NostalgiaCard(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(n, style = MaterialTheme.typography.headlineMedium, color = Brand.Gold)
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start)
                }
            }
        }
    }
}
