package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import kotlin.test.Test

class SyncTypeFilterE2ETest {
    @Test
    fun userCanSelectInternalSynchronizationsFromHistoryFilter() = e2eTest(config = lSyncE2EConfig) {
        expectHistoryScreen()
        click(Selector.Auto("Filter by device type"))
        assertVisible(Selector.Text("Source"))
        assertVisible(Selector.Text("Destination"))
        assertVisible(Selector.Text("Internal"))
        assertVisible(Selector.Text("All"))

        click(Selector.Text("Internal"))

        assertNotVisible(Selector.Text("Source"))
        assertNotVisible(Selector.Text("Destination"))
        expectHistoryScreen()
        click(Selector.Auto("Filter by device type"))
        click(Selector.Text("All"))
        assertNotVisible(Selector.Text("Source"))
    }
}
