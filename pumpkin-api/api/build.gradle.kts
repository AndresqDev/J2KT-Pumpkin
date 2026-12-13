import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.util.Properties
import java.util.concurrent.TimeUnit

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.mavenPublish)
}

group = "org.pumpkinmc"
version = providers.gradleProperty("pumpkinApiVersion").getOrElse("0.2.0")

base {
    archivesName.set("pumpkin-api-kt")
}

repositories {
    mavenCentral()
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmWasi {
        nodejs()
    }
}

mavenPublishing {
    coordinates("org.pumpkinmc", "pumpkin-api-kt", version.toString())
    pom {
        name.set("Pumpkin Plugin API for Kotlin")
        description.set("Kotlin/Wasm (WASI) plugin API bindings for the Pumpkin Minecraft server.")
    }
}

val witBindgen = providers.environmentVariable("WIT_BINDGEN_BIN")
val witDirectory = rootProject.layout.projectDirectory.dir("wit/v0.2")
val generatedBindings = layout.projectDirectory.dir("src/wasmWasiMain/generated")

val generateWitBindings by tasks.registering(Exec::class) {
    group = "build"
    description = "Regenerates the checked-in Kotlin bindings for the vendored Pumpkin API. Requires WIT_BINDGEN_BIN (the async Kotlin backend)."

    doFirst {
        check(witBindgen.isPresent) {
            "Set WIT_BINDGEN_BIN to a wit-bindgen build with Kotlin async support before regenerating bindings."
        }
    }

    inputs.dir(witDirectory)
    inputs.property("kotlinPackage", "pumpkin")
    inputs.property("kotlinImports", "plugin.*")
    outputs.dir(generatedBindings)

    doFirst {
        val outputDirectory = generatedBindings.asFile
        check(outputDirectory.deleteRecursively() || !outputDirectory.exists()) {
            "Could not remove stale bindings from $outputDirectory"
        }
        check(outputDirectory.mkdirs() || outputDirectory.isDirectory) {
            "Could not create bindings directory $outputDirectory"
        }
    }

    commandLine(
        witBindgen.get(),
        "kotlin",
        "--kotlin-imports", "plugin.*",
        "--kotlin-package-name", "pumpkin",
        "--sync", "import:all",
        witDirectory.asFile.absolutePath,
        "--out-dir", generatedBindings.asFile.absolutePath,
    )
}

kotlin {
    sourceSets.named("wasmWasiMain") {
        kotlin.srcDir(generatedBindings)
    }
}

tasks.named<Jar>("wasmWasiSourcesJar") {
    from(rootProject.layout.projectDirectory.dir("wit/v0.2")) {
        into("wit/v0.2")
    }
    from(rootProject.layout.projectDirectory.dir("wasi")) {
        include("wasi_snapshot_preview1.wasm")
        into("wasi")
    }
}
