import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform") version "2.5.0"
    id("org.pumpkinmc.plugin") version "0.2.0"
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmWasi {
        nodejs()
        binaries.executable()
    }

    sourceSets {
        val wasmWasiMain by getting {
            kotlin.srcDir("build/generated/kotlin")
            kotlin.srcDir(rootProject.projectDir.parentFile.parentFile.resolve("pumpkin-compat/src/wasmWasiMain/kotlin"))
        }
    }
}

pumpkin {
    apiVersion.set(providers.environmentVariable("PUMPKIN_API_VERSION").orElse("0.2.0"))
    pluginClass.set("example.packets.PacketUseCasePlugin")
}
