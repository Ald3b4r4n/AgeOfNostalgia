// AGP 9 traz Kotlin integrado para o módulo Android; o KGP do classpath atende
// os módulos JVM (core e desktop) e mantém todos no mesmo compilador.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose.multiplatform) apply false
}

// Versão única do projeto (desktop e Android). Sobrescreva com -Pnostalgia.version=1.2.3
val nostalgiaVersion: String = providers.gradleProperty("nostalgia.version").orElse("1.3.0").get()
allprojects {
    extra["nostalgiaVersion"] = nostalgiaVersion
}

// ---------------------------------------------------------------------------
// O motor com as mudanças do Age of Nostalgia: uma cópia do submódulo
// engine/openaok (que fica intocado) com engine/patches/*.patch aplicados, em
// build/engine/openaok. O Android e o Windows compilam essa cópia.
// ---------------------------------------------------------------------------
val patchedEngine = layout.buildDirectory.dir("engine/openaok")
tasks.register("patchEngine") {
    val source = file("engine/openaok")
    val patches = fileTree("engine/patches") { include("*.patch") }
    inputs.files(fileTree(source) { exclude(".git", ".git/**") })
    inputs.files(patches)
    outputs.dir(patchedEngine)
    doLast {
        val out = patchedEngine.get().asFile
        out.deleteRecursively()
        source.copyRecursively(out) { _, e -> throw e }
        File(out, ".git").delete()
        for (patch in patches.files.sortedBy { it.name }) {
            // Sem procurar um repositório acima da cópia (o do projeto).
            val process = ProcessBuilder("git", "apply", "--whitespace=nowarn", "--ignore-whitespace", patch.absolutePath)
                .directory(out).redirectErrorStream(true)
                .apply { environment()["GIT_CEILING_DIRECTORIES"] = out.parentFile.absolutePath }
                .start()
            val log = process.inputStream.bufferedReader().readText()
            if (process.waitFor() != 0) throw GradleException("O patch ${patch.name} não se aplica ao motor:\n$log")
        }
    }
}
