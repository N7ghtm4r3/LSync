import org.gradle.jvm.tasks.Jar
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.compose.components.resources)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.tecknobit.lsync.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.tecknobit.lsync"
            // Native installers require a numeric version; the release tag carries the RC suffix.
            packageVersion = rootProject.version.toString().substringBefore('-')
            macOS {
                iconFile.set(project.file("icons/lsync.icns"))
            }
            windows {
                iconFile.set(project.file("icons/lsync.ico"))
            }
            linux {
                iconFile.set(project.file("icons/lsync.png"))
            }
        }
    }
}

tasks.withType<Jar>()
    .matching { it.name == "packageUberJarForCurrentOS" }
    .configureEach {
        exclude(
            "META-INF/*.SF",
            "META-INF/*.RSA",
            "META-INF/*.DSA"
        )
    }
