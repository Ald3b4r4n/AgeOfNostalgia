import java.net.URI
import java.security.MessageDigest
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

val nostalgiaVersion = rootProject.extra["nostalgiaVersion"] as String
val openaokVersion = providers.gradleProperty("openaok.version").get()
val openaokSha = providers.gradleProperty("openaok.windowsSha256").get()

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

// Interface Compose compartilhada com o Android (mesmo código-fonte).
sourceSets["main"].kotlin.srcDir("../ui/src/main/kotlin")

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(libs.kotlinx.coroutines.swing)
}

// ---------------------------------------------------------------------------
// O motor para Windows (OpenAoK.exe, SDL2.dll, dump_dat.exe e os scripts de
// preparo, da release oficial do OpenAoK) e o Python embutido, baixados na build
// e conferidos pelo SHA-256. Vão para dentro do pacote como recursos do app.
// ---------------------------------------------------------------------------
data class Dep(val name: String, val url: String, val sha256: String)

val deps = listOf(
    Dep("OpenAoK-windows.zip", "https://github.com/Zaydme/openaok/releases/download/$openaokVersion/OpenAoK-windows-$openaokVersion.zip", openaokSha),
    Dep("python-embed.zip", "https://www.python.org/ftp/python/3.13.11/python-3.13.11-embed-amd64.zip",
        "1ec066fb61ba5e8c73e29e048cd07c26850f74585e3a116005135b31b8004890"),
)
val downloads = layout.buildDirectory.dir("downloads")

fun sha256(file: File): String = MessageDigest.getInstance("SHA-256").let { md ->
    file.inputStream().use { input ->
        val buf = ByteArray(1 shl 16)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            md.update(buf, 0, n)
        }
    }
    md.digest().joinToString("") { "%02x".format(it) }
}

val downloadRuntime = tasks.register("downloadRuntime") {
    outputs.dir(downloads)
    doLast {
        val dir = downloads.get().asFile.apply { mkdirs() }
        for (d in deps) {
            val file = File(dir, d.name)
            if (!file.isFile || sha256(file) != d.sha256) {
                logger.lifecycle("Baixando ${d.name}")
                URI(d.url).toURL().openStream().use { input -> file.outputStream().use { input.copyTo(it) } }
            }
            val got = sha256(file)
            if (got != d.sha256) {
                file.delete()
                throw GradleException("SHA-256 de ${d.name} não confere: $got")
            }
        }
    }
}

val runtimeResources = layout.buildDirectory.dir("runtimeResources")
val stageRuntime = tasks.register<Sync>("stageRuntime") {
    dependsOn(downloadRuntime)
    into(runtimeResources.map { it.dir("windows") })
    from(zipTree(downloads.map { it.file("OpenAoK-windows.zip") })) {
        include("OpenAoK/build/**", "OpenAoK/tools/**", "OpenAoK/LICENSE", "OpenAoK/THIRD_PARTY_NOTICES.md", "OpenAoK/LICENSES/**")
        eachFile { path = path.removePrefix("OpenAoK/").let { "engine/$it" } }
        includeEmptyDirs = false
    }
    from(zipTree(downloads.map { it.file("python-embed.zip") })) {
        // Sem o ._pth o Python monta o sys.path padrão (com a pasta do script),
        // que os scripts de preparo do OpenAoK esperam.
        exclude("*._pth")
        into("python")
    }
}

// Versão do app gerada a partir do Gradle.
val generateVersion = tasks.register("generateVersion") {
    val out = layout.buildDirectory.dir("generated/version")
    val v = nostalgiaVersion
    val engine = openaokVersion
    inputs.property("version", v)
    inputs.property("engine", engine)
    outputs.dir(out)
    doLast {
        val f = out.get().file("io/github/ald3b4r4n/nostalgia/desktop/BuildInfo.kt").asFile
        f.parentFile.mkdirs()
        f.writeText(
            "package io.github.ald3b4r4n.nostalgia.desktop\n\nobject BuildInfo {\n" +
                "    const val VERSION = \"$v\"\n    const val ENGINE = \"$engine\"\n}\n",
        )
    }
}
sourceSets["main"].kotlin.srcDir(generateVersion)

compose.desktop {
    application {
        mainClass = "io.github.ald3b4r4n.nostalgia.desktop.MainKt"
        jvmArgs += listOf("-Xms64m", "-Xmx512m", "-Dfile.encoding=UTF-8", "-Dsun.stdout.encoding=UTF-8")

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "AgeOfNostalgia"
            packageVersion = nostalgiaVersion
            // Só ASCII: o jpackage grava a descrição no .exe sem UTF-8.
            description = "Age of Nostalgia launcher"
            vendor = "A&R Software Development"
            copyright = "Copyright 2026 Antonio Rafael. MIT License."
            licenseFile.set(rootProject.file("LICENSE"))
            appResourcesRootDir.set(runtimeResources)
            modules("java.naming", "jdk.unsupported", "java.net.http", "java.prefs", "jdk.crypto.ec")

            windows {
                iconFile.set(rootProject.file("art/nostalgia.ico"))
                menuGroup = "Age of Nostalgia"
                menu = true
                shortcut = true
                dirChooser = true
                perUserInstall = true
                // Fixo para que novas versões atualizem a instalação existente.
                upgradeUuid = "8c1e2f4a-6b3d-4c5e-9f71-2a3b4c5d6e7f"
            }
        }
    }
}

tasks.matching { it.name in setOf("prepareAppResources", "run", "createDistributable", "packageExe", "packageMsi") }.configureEach {
    dependsOn(stageRuntime)
}
