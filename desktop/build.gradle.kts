import java.net.URI
import java.security.MessageDigest
import java.util.Properties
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
    // O motor com os patches é compilado aqui (OpenAoK.exe e SDL2.dll); da
    // release oficial ficam o dump_dat e os scripts de preparo.
    Dep("SDL2-2.32.10.tar.gz", "https://github.com/libsdl-org/SDL/releases/download/release-2.32.10/SDL2-2.32.10.tar.gz",
        "5f5993c530f084535c65a6879e9b26ad441169b3e25d789d83287040a9ca5165"),
    Dep("freetype-2.13.3.tar.gz", "https://github.com/freetype/freetype/archive/refs/tags/VER-2-13-3.tar.gz",
        "bc5c898e4756d373e0d991bab053036c5eb2aa7c0d5c67e8662ddc6da40c4103"),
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

// ---------------------------------------------------------------------------
// O motor para Windows, da cópia com os patches (:patchEngine). O cl do MSVC
// não tem __int128, que o motor usa: compila o clang-cl do NDK (r30 ou mais
// novo, Clang 20+ que a biblioteca do MSVC pede) sobre os cabeçalhos e
// bibliotecas do Visual Studio Build Tools, com o CMake e o Ninja do Android SDK.
// ---------------------------------------------------------------------------
val sdkDir: File = run {
    val props = Properties()
    rootProject.file("local.properties").takeIf { it.isFile }?.reader()?.use { props.load(it) }
    val path = props.getProperty("sdk.dir") ?: System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
    File(path ?: throw GradleException("Android SDK não encontrado (local.properties sdk.dir ou ANDROID_HOME)."))
}
val engineDeps = layout.buildDirectory.dir("engineDeps")
val extractEngineDeps = tasks.register<Sync>("extractEngineDeps") {
    dependsOn(downloadRuntime)
    into(engineDeps)
    from(tarTree(downloads.map { it.file("SDL2-2.32.10.tar.gz") }))
    from(tarTree(downloads.map { it.file("freetype-2.13.3.tar.gz") }))
}
val engineBuild = layout.buildDirectory.dir("engine")
val buildEngine = tasks.register("buildEngine") {
    dependsOn(extractEngineDeps, ":patchEngine")
    val patched = rootProject.layout.buildDirectory.dir("engine/openaok")
    inputs.dir(patched)
    inputs.dir(file("engine"))
    outputs.dir(engineBuild.map { it.dir("out") })
    doLast {
        val ndk = sdkDir.resolve("ndk").listFiles().orEmpty()
            .filter { (it.name.substringBefore('.').toIntOrNull() ?: 0) >= 30 }
            .maxByOrNull { it.name.substringBefore('.').toInt() }
            ?: throw GradleException("O motor para Windows precisa do NDK r30 ou mais novo em ${sdkDir}/ndk.")
        val llvm = ndk.resolve("toolchains/llvm/prebuilt/windows-x86_64/bin")
        val cmakeBin = sdkDir.resolve("cmake").listFiles().orEmpty().maxByOrNull { it.name }?.resolve("bin")
            ?: throw GradleException("CMake do Android SDK não encontrado em ${sdkDir}/cmake.")
        val vswhere = File(System.getenv("ProgramFiles(x86)") ?: "C:/Program Files (x86)",
            "Microsoft Visual Studio/Installer/vswhere.exe")
        if (!vswhere.isFile) throw GradleException("Visual Studio Build Tools (C++) não encontrado.")
        val vs = ProcessBuilder(vswhere.path, "-latest", "-products", "*", "-requires",
            "Microsoft.VisualStudio.Component.VC.Tools.x86.x64", "-property", "installationPath")
            .start().inputStream.bufferedReader().readText().trim()
        if (vs.isEmpty()) throw GradleException("Visual Studio Build Tools sem as ferramentas C++ (x64).")
        val work = engineBuild.get().asFile.apply { mkdirs() }
        val out = File(work, "out")
        fun f(file: File) = file.absolutePath.replace('\\', '/')
        val script = File(work, "build.cmd")
        script.writeText(
            listOf(
                "@echo off",
                "call \"$vs\\VC\\Auxiliary\\Build\\vcvars64.bat\" >nul || exit /b 1",
                "set \"PATH=${cmakeBin.absolutePath};%PATH%\"",
                "cmake -S \"${f(file("engine"))}\" -B \"${f(out)}\" -G Ninja -DCMAKE_BUILD_TYPE=Release" +
                    " \"-DCMAKE_C_COMPILER=${f(llvm.resolve("clang-cl.exe"))}\"" +
                    " \"-DCMAKE_CXX_COMPILER=${f(llvm.resolve("clang-cl.exe"))}\"" +
                    " \"-DCMAKE_RC_COMPILER=${f(llvm.resolve("llvm-rc.exe"))}\"" +
                    " \"-DCMAKE_AR=${f(llvm.resolve("llvm-lib.exe"))}\"" +
                    " \"-DCMAKE_MAKE_PROGRAM=${f(cmakeBin.resolve("ninja.exe"))}\"" +
                    " \"-DENGINE_DIR=${f(patched.get().asFile)}\"" +
                    " \"-DDEPS_DIR=${f(engineDeps.get().asFile)}\" || exit /b 1",
                "cmake --build \"${f(out)}\" --target OpenAoK || exit /b 1",
            ).joinToString("\r\n", postfix = "\r\n"),
        )
        val process = ProcessBuilder("cmd", "/c", script.absolutePath).redirectErrorStream(true).start()
        val log = File(work, "build.log")
        log.outputStream().use { process.inputStream.copyTo(it) }
        if (process.waitFor() != 0) {
            throw GradleException("Falha ao compilar o motor para Windows:\n" + log.readLines().takeLast(40).joinToString("\n"))
        }
    }
}

val runtimeResources = layout.buildDirectory.dir("runtimeResources")
val stageRuntime = tasks.register<Sync>("stageRuntime") {
    dependsOn(downloadRuntime, buildEngine)
    into(runtimeResources.map { it.dir("windows") })
    from(engineBuild.map { it.dir("out") }) {
        include("OpenAoK.exe")
        into("engine/build")
    }
    from(engineBuild.map { it.dir("out/SDL2") }) {
        include("SDL2.dll")
        into("engine/build")
    }
    from(zipTree(downloads.map { it.file("OpenAoK-windows.zip") })) {
        include("OpenAoK/build/**", "OpenAoK/tools/**", "OpenAoK/LICENSE", "OpenAoK/THIRD_PARTY_NOTICES.md", "OpenAoK/LICENSES/**")
        exclude("OpenAoK/build/OpenAoK.exe", "OpenAoK/build/SDL2.dll")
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
    // O motor instalado na pasta do jogo é trocado quando este muda: a versão
    // do OpenAoK e a do Age of Nostalgia (que traz os patches).
    val engine = "$openaokVersion+nostalgia-$nostalgiaVersion"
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
