package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import kotlin.test.Test

class SyncNavigationE2ETest {

    @Test
    fun userCanOpenANewSynchronizationAndReturnToHistory() = e2eTest(config = lSyncE2EConfig) {
        openNewSynchronization()

        click(Selector.Auto("Nav back"))

        expectHistoryScreen()
        assertNotVisible(Selector.Text("New sync"))
    }

}
