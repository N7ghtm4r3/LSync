package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import io.github.aryapreetam.parikshan.protocol.first
import org.junit.jupiter.api.condition.EnabledIfSystemProperty
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

// The runner is JVM-based, but these tests operate the real packaged target application.
@EnabledIfSystemProperty(named = "parikshan.target", matches = "desktop|android|ios|wasm|web")
class SyncMatrixE2ETest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("matrix")
    @Timeout(120)
    fun userSynchronizesFoldersAndOpensTheSavedResult(case: SyncMatrixCase) = e2eTest(config = lSyncE2EConfig) {
        SyncMatrixFixture(case).use { fixture ->
            relaunchApp()
            openNewSynchronization()
            withFilePicker(fixture.source.path) { click(Selector.Auto("From").first()) }
            withFilePicker(fixture.destination.path) { click(Selector.Auto("To").first()) }
            assertVisible(Selector.Text(fixture.source.name))
            assertVisible(Selector.Text(fixture.destination.name))
            fixture.completeStaging()
            click(Selector.Auto("Select sync targets"))
            assertVisible(Selector.Text("Sync completed"))
            fixture.assertFiles()
            click(Selector.Text("Continue"))
            expectHistoryScreen()
            val cardLabel = fixture.assertSavedResult()
            click(Selector.Auto(cardLabel).first())
            assertVisible(Selector.Text("Devices"))
            assertVisible(Selector.Text(fixture.selectedSource.path))
            assertVisible(Selector.Text(fixture.selectedDestination.path))

        }
        println("MATRIX_VERIFIED $case")
    }

    companion object {
        @BeforeAll
        @JvmStatic
        @Timeout(120)
        fun verifyTargetReadiness() = e2eTest(config = lSyncE2EConfig) {
            val target = System.getProperty("parikshan.target")
            if (target == "android" || target == "wasm" || target == "web") {
                // Keep the real missing UI/picker prerequisite red; do not execute dependent cases.
                openNewSynchronization()
                try {
                    withFilePicker("folders/source-initial") { click(Selector.Auto("From").first()) }
                    assertVisible(Selector.Text("source-initial"))
                } finally {
                    click(Selector.Auto("Back"))
                }
                matrixDevice().close()
            } else {
                SyncMatrixFixture(matrix().first()).use { fixture ->
                    relaunchApp()
                    openNewSynchronization()
                    try {
                        withFilePicker(fixture.source.path) { click(Selector.Auto("From").first()) }
                        withFilePicker(fixture.destination.path) { click(Selector.Auto("To").first()) }
                        assertVisible(Selector.Text(fixture.source.name))
                        assertVisible(Selector.Text(fixture.destination.name))
                        fixture.completeStaging()
                    } finally {
                        click(Selector.Auto("Back"))
                    }
                }
            }
        }

        @AfterAll
        @JvmStatic
        @Timeout(120)
        fun restoreRunningApplication() {
            if (System.getProperty("parikshan.target") in setOf("desktop", "ios")) {
                e2eTest(config = lSyncE2EConfig) { relaunchApp() }
            }
        }

        @JvmStatic
        fun matrix(): List<SyncMatrixCase> {
            val resource = requireNotNull(SyncMatrixE2ETest::class.java.getResourceAsStream("/sync/matrix.json"))
            val cases = resource.bufferedReader().use { decodeSyncMatrix(it.readText()) }
            val selected = System.getenv("LSYNC_MATRIX_SCENARIO") ?: return cases
            return cases.filter { it.id == selected }.also {
                require(it.isNotEmpty()) { "Unknown LSYNC_MATRIX_SCENARIO: $selected" }
            }
        }
    }
}
