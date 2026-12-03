import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":core"))
    implementation(project(":shim"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.8.1")
    implementation("org.jetbrains.skiko:skiko-awt:0.8.15")
    // Media & PSD
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    // FFmpeg via javacv for export
    implementation("org.bytedeco:javacv-platform:1.5.10")
    implementation("com.github.junrar:junrar:7.5.5")
}

compose.desktop {
    application {
        mainClass = "com.vibetoon.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = "VibeToon"
            packageVersion = "0.5.0"
            vendor = "hochykvasik"
            description = "VibeToon - 2D Animation Studio for Windows (ported from Android)"
            copyright = "© hochykvasik"
            windows {
                iconFile.set(project.file("src/main/resources/icons/vibetoon.ico"))
                menuGroup = "VibeToon"
                upgradeUuid = "A1B2C3D4-E5F6-7890-ABCD-EF1234567890"
                perUserInstall = true
            }
            linux { iconFile.set(project.file("src/main/resources/icons/vibetoon.png")) }
            macOS { iconFile.set(project.file("src/main/resources/icons/vibetoon.icns")); bundleID = "com.vibetoon.desktop" }
        }
        buildTypes.release.proguard { isEnabled = false }
    }
}

// Native C++: desktop OpenGL render (was Android GLESv3)
tasks.register<Exec>("buildNative") {
    workingDir = file("src/main/cpp")
    commandLine("cmake", "-B", "build", "-DCMAKE_BUILD_TYPE=Release")
    doLast { exec { commandLine("cmake", "--build", "build", "--config", "Release") } }
}
