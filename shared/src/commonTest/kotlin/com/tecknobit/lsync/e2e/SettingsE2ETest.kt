package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.E2ETestScope
import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import kotlin.test.Test

class SettingsE2ETest {
    @Test
    fun userCanInspectSettingsAndReturnToHistory() = e2eTest(config = lSyncE2EConfig) {
        withSettingsCleanup(action = {
            openSettings()
            assertVisible(Selector.Text("Language"))
            assertVisible(Selector.Text("Appearance"))
            assertVisible(Selector.Text("Sync preferences"))
            assertVisible(Selector.Text("Overwrite files"))
            assertVisible(Selector.Text("Delete stale files"))
        }, cleanup = {
            if (hasVisibleNode(Selector.Text("Close"))) closeSettings()
        })
        expectHistoryScreen()
    }
}

private suspend fun E2ETestScope.openSettings() {
    assertVisible(Selector.Text("Syncs"))
    click(Selector.Auto("Settings"))
    assertVisible(Selector.Text("Session"))
    assertVisible(Selector.Text("Close"))
}

private suspend fun E2ETestScope.closeSettings() {
    click(Selector.Text("Close"))
    assertNotVisible(Selector.Text("Sync preferences"))
}

private suspend fun withSettingsCleanup(action: suspend () -> Unit, cleanup: suspend () -> Unit) {
    var failure: Throwable? = null
    try {
        action()
    } catch (error: Throwable) {
        failure = error
        throw error
    } finally {
        try {
            cleanup()
        } catch (cleanupError: Throwable) {
            val originalFailure = failure
            if (originalFailure == null) throw cleanupError
            originalFailure.addSuppressed(cleanupError)
        }
    }
}
