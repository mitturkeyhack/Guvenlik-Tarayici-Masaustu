import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.0"
}

group = "com.erkamyazilim"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(compose.components.resources)

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("net.dongliu:apk-parser:2.6.10")

    testImplementation(kotlin("test-junit5"))
}

kotlin {
    jvmToolchain(17)
}

tasks.test {
    useJUnitPlatform()
}

compose.desktop {
    application {
        mainClass = "com.erkamyazilim.guvenliktarayicidesktop.MainKt"

        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "GuvenlikTarayici"
            packageVersion = "1.0.0"
            description = "Kendi Android uygulamalarınız için APK/AAB güvenlik tarayıcı"
            vendor = "Erkam Yazılım"

            windows {
                menuGroup = "Guvenlik Tarayici"
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "F47AC10B-58CC-4372-A567-0E02B2C3D479"
            }
        }
    }
}
