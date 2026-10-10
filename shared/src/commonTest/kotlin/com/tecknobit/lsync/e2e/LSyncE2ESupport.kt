package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.E2ETestConfig
import io.github.aryapreetam.parikshan.E2ETestScope
import io.github.aryapreetam.parikshan.protocol.Selector

internal val lSyncE2EConfig = E2ETestConfig(defaultWaitTimeoutMs = 30_000L)

internal suspend fun E2ETestScope.expectHistoryScreen() {
    assertVisible(Selector.Text("Synchronizations"))
    assertVisible(Selector.Auto("Search by device name"))
}

internal suspend fun E2ETestScope.openNewSynchronization() {
    expectHistoryScreen()
    click(Selector.Auto("Add"))
    assertVisible(Selector.Text("New sync"))
    assertVisible(Selector.Auto("From"))
    assertVisible(Selector.Auto("To"))
}
