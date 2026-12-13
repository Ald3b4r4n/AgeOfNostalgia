package io.github.ald3b4r4n.nostalgia.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.InstallDesktop
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.core.Format
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.Updater
import io.github.ald3b4r4n.nostalgia.ui.components.Emblem
import io.github.ald3b4r4n.nostalgia.ui.components.GoldProgressBar
import io.github.ald3b4r4n.nostalgia.ui.components.NostalgiaCard
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand
import io.github.ald3b4r4n.nostalgia.core.tr

private const val SITE = "https://antoniorafael.com.br"
private const val GITHUB = "https://github.com/Ald3b4r4n"
private const val LINKEDIN = "https://www.linkedin.com/in/antonio-rafael-souza-cruz-de-noronha-249539111/"

/** Componentes de terceiros e suas licenças (o aviso que cada licença pede). */
private val NOTICES get() = listOf(
    "OpenAoK" to tr("Motor do jogo · MIT · © 2026 Zaydme8 e colaboradores", "Motor del juego · MIT · © 2026 Zaydme8 y colaboradores", "Game engine · MIT · © 2026 Zaydme8 and contributors"),
    "SDL 2" to tr("Janela, áudio e entrada · zlib", "Ventana, audio y entrada · zlib", "Window, audio and input · zlib"),
    "FreeType" to tr("Fontes · FreeType License · © The FreeType Project", "Fuentes · FreeType License · © The FreeType Project", "Fonts · FreeType License · © The FreeType Project"),
    "EnTT, nlohmann/json, stb_image" to tr("Bibliotecas do motor · MIT", "Bibliotecas del motor · MIT", "Engine libraries · MIT"),
    "minimp3" to tr("Música · CC0", "Música · CC0", "Music · CC0"),
    tr("Decodificador Indeo 5 (FFmpeg)", "Decodificador Indeo 5 (FFmpeg)", "Indeo 5 decoder (FFmpeg)") to tr("Vídeos do jogo · LGPL-2.1", "Vídeos del juego · LGPL-2.1", "Game videos · LGPL-2.1"),
    "genieutils" to tr("Leitura do EMPIRES2.DAT no preparo · LGPL-3.0", "Lectura de EMPIRES2.DAT en la preparación · LGPL-3.0", "Reads EMPIRES2.DAT during setup · LGPL-3.0"),
    "libmspack" to tr("Extração do EMPIRES2.CAB no Android · LGPL-2.1", "Extracción de EMPIRES2.CAB en Android · LGPL-2.1", "Extracts EMPIRES2.CAB on Android · LGPL-2.1"),
    "Python" to tr("Scripts de preparo embutidos · PSF License", "Scripts de preparación integrados · PSF License", "Bundled setup scripts · PSF License"),
    "Liberation Sans" to tr("Fonte no lugar do Arial · SIL Open Font License 1.1", "Fuente en lugar de Arial · SIL Open Font License 1.1", "Font in place of Arial · SIL Open Font License 1.1"),
    "Kotlin, Jetpack Compose, Compose Multiplatform" to "Launcher · Apache 2.0",
)

@Composable
fun AboutScreen(state: AppState) {
    val uri = LocalUriHandler.current
    fun open(url: String) = runCatching { uri.openUri(url) }
    val photo = remember { state.platform.imageResource("about_photo.jpg") }
    var showNotices by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 760.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(
                Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(28.dp)).background(Brand.hero),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val photoModifier = Modifier.size(112.dp).clip(CircleShape).border(3.dp, Brand.Gold, CircleShape)
                    if (photo != null) {
                        Image(photo, contentDescription = "Antônio Rafael", contentScale = ContentScale.Crop, modifier = photoModifier)
                    } else {
                        Box(photoModifier.background(Color.White.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Person, null, Modifier.size(56.dp), tint = Color.White)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Antônio Rafael", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(tr("Desenvolvedor Android e Desktop", "Desarrollador Android y Desktop", "Android and Desktop Developer"), style = MaterialTheme.typography.titleMedium, color = Brand.GoldLight)
                    Spacer(Modifier.height(4.dp))
                    Text("CEO — A&R Software Development", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                }
            }

            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                UpdateCard(state.updater)

                Text(
                    tr("Projeto e desenvolvo aplicativos Android, nativos em Kotlin e multiplataforma em Flutter, ", "Diseño y desarrollo aplicaciones Android, nativas en Kotlin y multiplataforma en Flutter, ", "I design and build Android apps, native in Kotlin and cross-platform in Flutter, ") +
                        tr("e softwares para desktop em C++, C# e Python. Arquitetura sólida, desempenho e qualidade, ", "y software de escritorio en C++, C# y Python. Arquitectura sólida, rendimiento y calidad, ", "and desktop software in C++, C# and Python. Solid architecture, performance and quality, ") +
                        tr("do protótipo à entrega.", "del prototipo a la entrega.", "from prototype to delivery."),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    tr("Engenheiro de Software, policial militar, casado e pai. Fundei a A&R Software Development ", "Ingeniero de software, policía militar, casado y padre. Fundé A&R Software Development ", "Software engineer, military police officer, husband and father. I founded A&R Software Development ") +
                        tr("para construir produtos digitais que resolvem problemas reais do dia a dia.", "para crear productos digitales que resuelven problemas reales del día a día.", "to build digital products that solve real everyday problems."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                StackCard(Icons.Rounded.PhoneAndroid, "Android", tr("Apps nativos e multiplataforma, offline-first.", "Apps nativas y multiplataforma, offline-first.", "Native and cross-platform apps, offline-first."),
                    listOf("Kotlin", "Jetpack Compose", "Flutter", "Dart", "Room"), Color(0xFFE3707A))
                StackCard(Icons.Rounded.Computer, "Desktop", tr("Software para Windows, do utilitário ao runtime nativo.", "Software para Windows, de la utilidad al runtime nativo.", "Windows software, from utilities to native runtimes."),
                    listOf("C++", "C#", "Python", "Kotlin", "Compose Multiplatform", "CMake"), Brand.Gold)

                Text("Links", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
                LinkRow(Icons.Rounded.Language, tr("Site e portfólio", "Sitio y portafolio", "Website and portfolio"), "antoniorafael.com.br") { open(SITE) }
                LinkRow(Icons.Rounded.Code, tr("Repositório do Age of Nostalgia", "Repositorio de Age of Nostalgia", "Age of Nostalgia repository"), state.updater.repoUrl.removePrefix("https://")) {
                    open(state.updater.repoUrl)
                }
                LinkRow(Icons.Rounded.Code, "GitHub", "github.com/Ald3b4r4n") { open(GITHUB) }
                LinkRow(Icons.Rounded.Work, "LinkedIn", "Antônio Rafael Souza Cruz de Noronha") { open(LINKEDIN) }

                NostalgiaCard(Modifier.fillMaxWidth().animateContentSize()) {
                    Row(
                        Modifier.fillMaxWidth().clickable { showNotices = !showNotices }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Gavel, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("Licenças", "Licencias", "Licenses"), style = MaterialTheme.typography.titleSmall)
                            Text(tr("Código aberto usado no app", "Código abierto usado en la app", "Open source used in the app"), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(if (showNotices) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                    }
                    if (showNotices) {
                        NOTICES.forEach { (name, text) ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Text(name, style = MaterialTheme.typography.titleSmall)
                                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            tr("Age of Empires II é marca da Microsoft. Este projeto não tem vínculo com a Microsoft e não ", "Age of Empires II es una marca de Microsoft. Este proyecto no tiene vínculo con Microsoft y no ", "Age of Empires II is a trademark of Microsoft. This project is not affiliated with Microsoft and does not ") +
                                tr("inclui nenhum arquivo do jogo: os dados vêm do CD do próprio jogador.", "incluye ningún archivo del juego: los datos vienen del CD del propio jugador.", "include any game file: the data comes from the player's own CD."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Emblem(40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Age of Nostalgia ${state.platform.appVersion}", style = MaterialTheme.typography.titleSmall)
                        Text("Kotlin + Compose", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    tr("Feito no Brasil por Antônio Rafael", "Hecho en Brasil por Antônio Rafael", "Made in Brazil by Antônio Rafael"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StackCard(icon: ImageVector, title: String, lead: String, tech: List<String>, accent: Color) {
    NostalgiaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = accent)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(lead, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tech.forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    NostalgiaCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
        }
    }
}

/** Cartão do updater: verificar, baixar com progresso e instalar a release do GitHub. */
@Composable
fun UpdateCard(updater: Updater, modifier: Modifier = Modifier) {
    val state by updater.state.collectAsState()
    val uri = LocalUriHandler.current
    val highlight = state is Updater.State.Available || state is Updater.State.Downloading || state is Updater.State.Ready
    NostalgiaCard(modifier.fillMaxWidth().animateContentSize(), highlight = highlight) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (val s = state) {
                Updater.State.Idle -> {
                    Header(Icons.Rounded.SystemUpdate, tr("Versão ${updater.currentVersion}", "Versión ${updater.currentVersion}", "Version ${updater.currentVersion}"), tr("Atualizações pelo GitHub Releases", "Actualizaciones por GitHub Releases", "Updates through GitHub Releases"))
                    Button(onClick = { updater.check() }) { Text(tr("Verificar atualização", "Buscar actualización", "Check for updates")) }
                }
                Updater.State.Checking -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(tr("Consultando o GitHub…", "Consultando GitHub…", "Checking GitHub…"))
                }
                is Updater.State.UpToDate -> {
                    Header(Icons.Rounded.CheckCircle, tr("Você está na versão mais recente", "Tienes la versión más reciente", "You have the latest version"), tr("Instalada: ${updater.currentVersion} · Última: ${s.latest}", "Instalada: ${updater.currentVersion} · Última: ${s.latest}", "Installed: ${updater.currentVersion} · Latest: ${s.latest}"))
                    OutlinedButton(onClick = { updater.check() }) { Text(tr("Verificar de novo", "Buscar de nuevo", "Check again")) }
                }
                is Updater.State.Available -> {
                    val size = s.asset?.size?.takeIf { it > 0 }?.let { " · ${Format.bytes(it)}" } ?: ""
                    Header(Icons.Rounded.NewReleases, tr("Nova versão ${s.release.version}", "Nueva versión ${s.release.version}", "New version ${s.release.version}"), tr("Instalada: ${updater.currentVersion}$size", "Instalada: ${updater.currentVersion}$size", "Installed: ${updater.currentVersion}$size"))
                    if (s.release.notes.isNotBlank()) {
                        Text(
                            s.release.notes.lines().filterNot { it.startsWith("|") || it.startsWith("---") }.joinToString("\n").trim(),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState()),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (s.asset != null) {
                            Button(onClick = { updater.download(s.release) }) {
                                Icon(Icons.Rounded.CloudDownload, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Baixar e instalar", "Descargar e instalar", "Download and install"))
                            }
                        }
                        TextButton(onClick = { runCatching { uri.openUri(s.release.pageUrl) } }) { Text(tr("Ver no GitHub", "Ver en GitHub", "View on GitHub")) }
                    }
                }
                is Updater.State.Downloading -> {
                    Header(Icons.Rounded.CloudDownload, tr("Baixando ${s.release.version}…", "Descargando ${s.release.version}…", "Downloading ${s.release.version}…"), s.progress?.let { Format.percent(it) } ?: tr("Iniciando…", "Iniciando…", "Starting…"))
                    GoldProgressBar(s.progress ?: 0f, indeterminate = s.progress == null)
                    TextButton(onClick = { updater.cancel() }) { Text(tr("Cancelar", "Cancelar", "Cancel")) }
                }
                is Updater.State.Ready -> {
                    val desktop = s.file.name.endsWith(".exe", true) || s.file.name.endsWith(".msi", true)
                    Header(
                        if (desktop) Icons.Rounded.InstallDesktop else Icons.Rounded.InstallMobile,
                        tr("Pronto para instalar ${s.release.version}", "Listo para instalar ${s.release.version}", "Ready to install ${s.release.version}"),
                        if (desktop) tr("O launcher fecha e o instalador assume", "El launcher se cierra y el instalador toma el control", "The launcher closes and the installer takes over") else tr("APK verificado (assinatura e integridade)", "APK verificado (firma e integridad)", "APK verified (signature and integrity)"),
                    )
                    if (!updater.canInstall()) {
                        Text(tr("Permita que o Age of Nostalgia instale apps para concluir a atualização.", "Permite que Age of Nostalgia instale apps para completar la actualización.", "Allow Age of Nostalgia to install apps to finish the update."), style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { updater.requestInstallPermission() }) { Text(tr("Permitir", "Permitir", "Allow")) }
                            OutlinedButton(onClick = { updater.install(s.file) }) { Text(tr("Instalar", "Instalar", "Install")) }
                        }
                    } else {
                        Button(onClick = { updater.install(s.file) }) {
                            Icon(if (desktop) Icons.Rounded.InstallDesktop else Icons.Rounded.InstallMobile, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Instalar agora", "Instalar ahora", "Install now"))
                        }
                    }
                }
                is Updater.State.Failed -> {
                    Header(Icons.Rounded.ErrorOutline, tr("Não foi possível atualizar", "No se pudo actualizar", "Could not update"), s.message)
                    Button(onClick = { s.release?.let { updater.download(it) } ?: updater.check() }) { Text(tr("Tentar de novo", "Intentar de nuevo", "Try again")) }
                }
            }
        }
    }
}

@Composable
private fun Header(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
