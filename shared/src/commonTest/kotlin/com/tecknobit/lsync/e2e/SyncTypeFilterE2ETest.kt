package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import io.github.aryapreetam.parikshan.protocol.last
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

        // Android ranks exact text matches by area: the menu label follows the smaller badge/icon.
        click(if (targetPlatform == "android") Selector.Text("Internal").last() else Selector.Text("Internal"))

        assertNotVisible(Selector.Text("Source"))
        assertNotVisible(Selector.Text("Destination"))
        expectHistoryScreen()
        click(Selector.Auto("Filter by device type"))
        click(Selector.Text("All"))
        assertNotVisible(Selector.Text("Source"))
    }
}
