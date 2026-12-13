package io.github.ald3b4r4n.nostalgia.android

import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import io.github.ald3b4r4n.nostalgia.core.GameLayout
import io.github.ald3b4r4n.nostalgia.core.ImageFilter
import io.github.ald3b4r4n.nostalgia.core.LaunchOptions
import io.github.ald3b4r4n.nostalgia.core.ReleaseAsset
import io.github.ald3b4r4n.nostalgia.core.ReleaseInfo
import io.github.ald3b4r4n.nostalgia.core.SaveManager
import io.github.ald3b4r4n.nostalgia.core.Settings
import io.github.ald3b4r4n.nostalgia.ui.AppState
import io.github.ald3b4r4n.nostalgia.ui.DataState
import io.github.ald3b4r4n.nostalgia.ui.ImportSource
import io.github.ald3b4r4n.nostalgia.ui.NostalgiaApp
import io.github.ald3b4r4n.nostalgia.ui.Platform
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.openaok.game.GameActivity
import io.github.ald3b4r4n.nostalgia.core.tr

class MainActivity : ComponentActivity() {

    private val files by lazy { GameFiles(this) }
    private val dataState = MutableStateFlow<DataState>(DataState.Missing)
    private var watchJob: Job? = null

    private val pickDisc = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) startPrep(uri)
    }

    private val platform = object : Platform {
        override val appVersion: String = BuildConfig.VERSION_NAME
        override val isDesktop = false
        override val settings by lazy { Settings(File(filesDir, "launcher.properties")) }
        override val saves by lazy { SaveManager(files.saveDir) }
        override val dataState: StateFlow<DataState> = this@MainActivity.dataState
        override val importSources get() = listOf(
            ImportSource("disc", tr("Escolher imagem do CD", "Elegir imagen del CD", "Choose CD image"), ".iso, .bin, .b6i, .img, .mdf"),
        )

        override fun startImport(sourceId: String) {
            pickDisc.launch(arrayOf("*/*"))
        }

        override fun cancelImport() {
            killPrep()
            files.clearStatus()
            refresh()
        }

        override fun removeGameData() {
            killPrep()
            lifecycleScope.launch(Dispatchers.IO) {
                files.gameDir.deleteRecursively()
                files.pythonHome.deleteRecursively()
                files.clearStatus()
                refresh()
            }
        }

        override fun refreshData() = refresh()

        override fun play(options: LaunchOptions, filter: ImageFilter) {
            startActivity(
                Intent(this@MainActivity, GameActivity::class.java)
                    .putExtra(GameActivity.EXTRA_ARGS, options.arguments(desktop = false).toTypedArray())
                    .putExtra(GameActivity.EXTRA_SCALE, filter.hint),
            )
        }

        override fun imageResource(name: String): ImageBitmap? = runCatching {
            assets.open(name).use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }.getOrNull()

        override fun copyText(text: String) {
            getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("cheat", text))
        }

        override val updateDir: File get() = File(cacheDir, "updates").apply { mkdirs() }

        override fun pickUpdateAsset(release: ReleaseInfo): ReleaseAsset? = release.asset { it.endsWith(".apk") }

        override fun verifyUpdate(file: File) = verifyApk(file)

        override fun canInstallUpdates(): Boolean = packageManager.canRequestPackageInstalls()

        override fun requestInstallPermission() {
            runCatching {
                startActivity(Intent(AndroidSettings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
            }
        }

        override fun installUpdate(file: File) {
            val uri = FileProvider.getUriForFile(this@MainActivity, "$packageName.files", file)
            startActivity(
                Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        platform.settings // carrega o idioma escolhido antes dos textos de estado
        refresh()
        setContent {
            val scope = rememberCoroutineScope()
            val state = remember { AppState(platform, scope) }
            NostalgiaApp(state)
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun startPrep(uri: Uri) {
        files.writeStatus(GameFiles.Status.RUNNING, null, tr("Preparando", "Preparando", "Preparing"), tr("Iniciando…", "Iniciando…", "Starting…"))
        PrepService.start(this, uri)
        refresh()
    }

    /** Lê o estado do preparo (arquivo escrito pelo processo :prep) e dos dados. */
    private fun refresh() {
        val status = files.readStatus()
        when {
            status?.status == GameFiles.Status.RUNNING -> {
                dataState.value = DataState.Working(status.title, status.detail, status.progress)
                watch()
            }
            status?.status == GameFiles.Status.FAILED -> dataState.value = DataState.Failed(status.title, status.detail)
            files.isReady() -> lifecycleScope.launch(Dispatchers.IO) {
                dataState.value = DataState.Ready(GameLayout.size(files.gameDir), tr("Memória interna do app", "Memoria interna de la app", "App internal storage"))
            }
            else -> dataState.value = DataState.Missing
        }
    }

    private fun watch() {
        if (watchJob?.isActive == true) return
        watchJob = lifecycleScope.launch {
            var grace = 0
            while (isActive) {
                delay(400)
                val status = withContext(Dispatchers.IO) { files.readStatus() }
                if (status == null) { refresh(); break }
                if (status.status != GameFiles.Status.RUNNING) {
                    if (status.status == GameFiles.Status.DONE) files.clearStatus()
                    refresh()
                    break
                }
                dataState.value = DataState.Working(status.title, status.detail, status.progress)
                // O processo do preparo morreu sem avisar (falta de memória, sistema)?
                grace = if (prepAlive()) 0 else grace + 1
                if (grace > 10) {
                    files.writeStatus(GameFiles.Status.FAILED, 0f, tr("O preparo foi interrompido pelo sistema. Tente de novo.", "El sistema interrumpió la preparación. Inténtalo de nuevo.", "The system interrupted the setup. Try again."), "")
                    refresh()
                    break
                }
            }
        }
    }

    private fun prepProcess() = getSystemService(ActivityManager::class.java).runningAppProcesses
        ?.firstOrNull { it.processName == "$packageName:prep" }

    private fun prepAlive() = prepProcess() != null

    private fun killPrep() {
        prepProcess()?.let { android.os.Process.killProcess(it.pid) }
        watchJob?.cancel()
    }

    /** O APK baixado precisa ser deste app e ter a mesma assinatura do instalado. */
    private fun verifyApk(apk: File) {
        val flags = PackageManager.GET_SIGNING_CERTIFICATES
        val archive = packageManager.getPackageArchiveInfo(apk.path, flags)
            ?: run { apk.delete(); throw IOException(tr("O arquivo baixado não é um APK válido", "El archivo descargado no es un APK válido", "The downloaded file is not a valid APK")) }
        if (archive.packageName != packageName) {
            apk.delete()
            throw IOException(tr("O APK é de outro aplicativo", "El APK es de otra aplicación", "The APK belongs to another app"))
        }
        val a = signatures(archive)
        val b = signatures(packageManager.getPackageInfo(packageName, flags))
        if (a.isNotEmpty() && b.isNotEmpty() && a != b) {
            apk.delete()
            throw IOException(tr("Assinatura diferente da instalada: atualização recusada", "Firma distinta de la instalada: actualización rechazada", "Signature differs from the installed one: update refused"))
        }
    }

    private fun signatures(info: PackageInfo): Set<String> {
        val signing = info.signingInfo ?: return emptySet()
        val sigs = if (signing.hasMultipleSigners()) signing.apkContentsSigners else signing.signingCertificateHistory
        return sigs.orEmpty().map { s ->
            MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    @Suppress("unused")
    private val sdk = Build.VERSION.SDK_INT
}
