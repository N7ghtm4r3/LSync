import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import io.github.aryapreetam.parikshan.gradle.E2ETestTask
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
import org.jetbrains.kotlin.gradle.plugin.mpp.TestExecutable

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.buildkonfig)
    alias(libs.plugins.parikshan)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
        iosTarget.binaries.withType(TestExecutable::class.java).configureEach {
            // KInfo reads bundle metadata even in the standalone native test executable.
            val testInfoPlist = project.file("src/iosTest/Info.plist")
            linkerOpts("-sectcreate", "__TEXT", "__info_plist", testInfoPlist.absolutePath)
            linkTaskProvider.configure {
                inputs.file(testInfoPlist).withPathSensitivity(PathSensitivity.RELATIVE)
            }
        }
    }

    jvm {
        testRuns.named("test") {
            executionTask.configure {
                useJUnitPlatform()
                exclude("**/SyncMatrixE2ETest.class")
                workingDir = temporaryDir
                systemProperty("java.util.prefs.userRoot", temporaryDir.resolve("preferences").absolutePath)
            }
        }
        compilerOptions {
            jvmTarget.set(JVM_21)
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        binaries.executable()
        browser {
            testTask {
                useKarma {
                    useChromeHeadless()
                    useConfigDirectory(file("src/wasmJsTest/karma.config.d"))
                }
            }
        }
    }

    jvmToolchain(21)
    
    android {
        namespace = "com.tecknobit.lsync.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JVM_21
        }
        androidResources {
           enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            implementation(libs.equinox.compose)
            implementation(libs.equinox.core)
            implementation(libs.equinox.navigation)
            implementation(libs.navigation.compose)
            implementation(libs.equinoxmisc.lazy.pagination.compose.ops)

            implementation(libs.adaptive)
            implementation(libs.adaptive.layout)
            implementation(libs.adaptive.navigation)
            implementation(libs.lazy.pagination.compose)

            implementation(libs.hooks2)

            implementation(libs.rikkaui.foundation)
            implementation(libs.rikkaui.components)

            implementation(libs.kinfo)
            implementation(libs.jetlime)
            implementation(libs.human.readable)

            implementation(libs.filekit.dialogs)
            implementation(libs.filekit.dialogs.compose)

            implementation(libs.localina)
        }

        val nonWebMain = create("nonWebMain") {
            dependsOn(getByName("commonMain"))
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.kmprefs)
            implementation(libs.kotlinx.serialization.json)
        }

        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testExt.junit)
        }

        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
        }

        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit5)
            implementation(libs.junit.jupiter.params)
            runtimeOnly(libs.junit.jupiter.engine)
        }

        getByName("androidMain") {
            dependsOn(nonWebMain)

            dependencies {
                implementation(libs.compose.uiToolingPreview)
                implementation(libs.compose.uiTooling)
                implementation(libs.android.driver)
            }
        }

        getByName("jvmMain") {
            dependsOn(nonWebMain)

            dependencies {
                implementation(libs.sqlite.driver)
            }
        }

        getByName("iosMain") {
            dependsOn(nonWebMain)

            dependencies {
                implementation(libs.native.driver)
            }
        }

        webMain.dependencies {
            implementation(libs.web.worker.driver)
            implementation(npm("@cashapp/sqldelight-sqljs-worker", "2.4.0"))
            implementation(npm("sql.js", "1.8.0"))
            implementation(devNpm("copy-webpack-plugin", "9.1.0"))
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

compose.desktop {
    application {
        nativeDistributions {
            linux {
                modules("jdk.security.auth")
            }
        }
    }
}

sqldelight {
    databases {
        register("LSyncDatabase") {
            packageName.set("com.tecknobit")
            generateAsync.set(true)
        }
    }
}

buildkonfig {
    packageName = "com.tecknobit.lsycn"
    objectName = "LSyncConfig"

    defaultConfigs {
        buildConfigField(
            type = STRING,
            name = "LOCAL_STORAGE_PATH",
            value = project.findProperty("localStoragePath").toString()
        )
    }
}

parikshan {
    desktopAppProjectPath.set(":desktopApp")
    wasmAppProjectPath.set(":webApp")
    desktopWindowTitle.set("LSync")
    startupTimeoutMs.set(90_000L)
}

// Register the parameterized host-runner class for every selected application target.
afterEvaluate {
    tasks.withType<E2ETestTask>().configureEach {
        e2eTestClasses.add("com.tecknobit.lsync.e2e.SyncMatrixE2ETest")
    }
}
