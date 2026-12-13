import java.net.URI
import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val nostalgiaVersion = rootProject.extra["nostalgiaVersion"] as String
// 1.2.3 -> 10203
val nostalgiaVersionCode = nostalgiaVersion.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    .let { (it.getOrElse(0) { 0 } * 10000) + (it.getOrElse(1) { 0 } * 100) + it.getOrElse(2) { 0 } }

val engineDir = rootProject.file("engine/openaok")
// O motor compilado: a cópia com os patches do Age of Nostalgia (tarefa :patchEngine).
val patchedEngineDir = rootProject.layout.buildDirectory.dir("engine/openaok").get().asFile
// Versão dos dados que este motor lê (a mesma do prepare_data.py do OpenAoK).
val dataVersion = Regex("(?m)^STAMP_VERSION = (\\d+)")
    .find(engineDir.resolve("tools/data/prepare_data.py").readText())!!.groupValues[1]

// ---------------------------------------------------------------------------
// Dependências nativas e o Python, baixados na build e conferidos pelo SHA-256.
// Ficam em android/build (apagado ao fim de scripts/build.ps1).
// ---------------------------------------------------------------------------
data class Dep(val name: String, val url: String, val sha256: String)

val deps = listOf(
    Dep("SDL2-2.32.10.tar.gz", "https://github.com/libsdl-org/SDL/releases/download/release-2.32.10/SDL2-2.32.10.tar.gz",
        "5f5993c530f084535c65a6879e9b26ad441169b3e25d789d83287040a9ca5165"),
    Dep("freetype-2.13.3.tar.gz", "https://github.com/freetype/freetype/archive/refs/tags/VER-2-13-3.tar.gz",
        "bc5c898e4756d373e0d991bab053036c5eb2aa7c0d5c67e8662ddc6da40c4103"),
    Dep("libmspack-1.11.tar.gz", "https://github.com/kyz/libmspack/archive/refs/tags/v1.11.tar.gz",
        "284e0e51fee991c40e8cbbc0f5e635f99722796a3642a14397989fc00b862f72"),
    Dep("python-3.15.3-aarch64-linux-android.tar.gz",
        "https://www.python.org/ftp/python/3.15.3/python-3.15.3-aarch64-linux-android.tar.gz",
        "d15c5fd798d5e159754a75ac7a20af3915a6204f2afa49fbc82b49eb367dbdeb"),
    Dep("liberation-fonts-ttf-2.1.5.tar.gz",
        "https://github.com/liberationfonts/liberation-fonts/files/7261482/liberation-fonts-ttf-2.1.5.tar.gz",
        "7191c669bf38899f73a2094ed00f7b800553364f90e2637010a69c0e268f25d0"),
)
val pythonVersion = "3.15"
val depsDir = layout.buildDirectory.dir("deps")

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

val downloadDeps = tasks.register("downloadNativeDeps") {
    val out = depsDir.map { it.dir("downloads") }
    outputs.dir(out)
    doLast {
        val dir = out.get().asFile.apply { mkdirs() }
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

val extractDeps = tasks.register<Sync>("extractNativeDeps") {
    dependsOn(downloadDeps)
    val dl = depsDir.get().dir("downloads")
    for (d in deps) from(tarTree(resources.gzip(dl.file(d.name)))) {
        // O pacote do Python traz um app de testes e links simbólicos que não precisamos.
        exclude("testbed/**", "**/libsqlite3.so.0", "prefix/lib/python$pythonVersion/test/**")
    }
    into(depsDir.map { it.dir("src") })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

val pythonPrefix = depsDir.map { it.dir("src/prefix") }

// Biblioteca padrão do Python, enxuta, num zip dentro dos assets (extraído no 1º preparo).
val stdlibZip = tasks.register<Zip>("zipPythonStdlib") {
    dependsOn(extractDeps)
    from(pythonPrefix.map { it.dir("lib/python$pythonVersion") }) {
        exclude(
            "test/**", "idlelib/**", "tkinter/**", "turtledemo/**", "ensurepip/**", "venv/**", "lib2to3/**",
            "pydoc_data/**", "sqlite3/**", "unittest/**", "**/__pycache__/**", "site-packages/**",
            "config-*/**", "lib-dynload/_test*", "lib-dynload/_ctypes_test*", "lib-dynload/xx*",
            "lib-dynload/_ssl*", "lib-dynload/_sqlite3*", "lib-dynload/_hashlib*", "lib-dynload/_remote_debugging*",
        )
        into("lib/python$pythonVersion")
    }
    archiveFileName.set("python.zip")
    destinationDirectory.set(layout.buildDirectory.dir("generated/prepAssets/prep"))
}

// Ferramentas de preparo do OpenAoK, o script do Age of Nostalgia e a Liberation Sans (no lugar do Arial).
val prepAssets = tasks.register<Sync>("prepAssets") {
    dependsOn(extractDeps, stdlibZip)
    into(layout.buildDirectory.dir("generated/prepAssets"))
    preserve { include("prep/python.zip") }
    from(engineDir.resolve("tools/data")) {
        include("*.py")
        into("prep/tools/data")
    }
    from("src/main/python") { into("prep/tools/data") }
    from(depsDir.map { it.dir("src/liberation-fonts-ttf-2.1.5") }) {
        include("LiberationSans-Regular.ttf", "LiberationSans-Bold.ttf", "LICENSE")
        into("prep/fonts")
    }
}

// libpython e o que ela carrega, ao lado das bibliotecas do app.
val pythonJniLibs = tasks.register<Sync>("pythonJniLibs") {
    dependsOn(extractDeps)
    from(pythonPrefix.map { it.dir("lib") }) {
        include("libpython$pythonVersion.so")
        into("arm64-v8a")
    }
    into(layout.buildDirectory.dir("generated/pythonJniLibs"))
}

// A camada Java do SDL2 (org.libsdl.app), como o OpenAoK a usa.
val sdlJava = tasks.register<Sync>("sdlJava") {
    from(engineDir.resolve("android/app/src/main/java")) { include("org/libsdl/**") }
    into(layout.buildDirectory.dir("generated/sdlJava"))
}

// Assinatura: keystore.properties na raiz (fora do Git) ou variáveis de ambiente.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.isFile) keystorePropsFile.inputStream().use { load(it) }
}
val envKeystore = System.getenv("NOSTALGIA_KEYSTORE_PATH")

android {
    namespace = "io.github.ald3b4r4n.nostalgia.android"
    compileSdk {
        version = release(37)
    }
    ndkVersion = "28.2.13676358"

    defaultConfig {
        applicationId = "io.github.ald3b4r4n.nostalgia"
        minSdk = 29
        targetSdk = 36
        versionCode = nostalgiaVersionCode
        versionName = nostalgiaVersion
        buildConfigField("int", "DATA_VERSION", dataVersion)
        buildConfigField("String", "PYTHON_VERSION", "\"$pythonVersion\"")
        ndk { abiFilters += listOf("arm64-v8a") }
        externalNativeBuild {
            cmake {
                arguments += listOf(
                    "-DANDROID_STL=c++_static",
                    "-DENGINE_DIR=${patchedEngineDir.absolutePath.replace('\\', '/')}",
                    "-DDEPS_DIR=${depsDir.get().dir("src").asFile.absolutePath.replace('\\', '/')}",
                    "-DPYTHON_VERSION=$pythonVersion",
                )
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.31.6"
        }
    }

    androidResources {
        localeFilters += listOf("pt-rBR", "es", "en")
        // Os assets já são zip/ttf/py; o padrão ignora alguns nomes que usamos.
        ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:!CVS:!thumbs.db:!picasa.ini:!*~"
    }

    sourceSets {
        getByName("main") {
            // Interface Compose compartilhada com o desktop (mesmo código-fonte).
            kotlin.directories.add("../ui/src/main/kotlin")
            java.directories.add(sdlJava.get().destinationDir.path)
            assets.directories.add(prepAssets.get().destinationDir.path)
            jniLibs.directories.add(pythonJniLibs.get().destinationDir.path)
        }
    }

    signingConfigs {
        if (keystorePropsFile.isFile) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        } else if (!envKeystore.isNullOrBlank()) {
            create("release") {
                storeFile = file(envKeystore)
                storePassword = System.getenv("NOSTALGIA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("NOSTALGIA_KEY_ALIAS")
                keyPassword = System.getenv("NOSTALGIA_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        jniLibs { useLegacyPackaging = true }
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }

    lint {
        checkReleaseBuilds = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

base {
    archivesName.set("AgeOfNostalgia-$nostalgiaVersion")
}

tasks.matching { it.name.startsWith("configureCMake") || it.name.startsWith("buildCMake") }.configureEach {
    dependsOn(extractDeps, ":patchEngine")
}
tasks.matching { it.name.startsWith("compile") || it.name.startsWith("merge") || it.name.startsWith("generate") || it.name.startsWith("lint") }.configureEach {
    if (name != "generateVersion") dependsOn(sdlJava, prepAssets, pythonJniLibs)
}

dependencies {
    implementation(project(":core"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.core)
    implementation(libs.kotlinx.coroutines.android)
}
