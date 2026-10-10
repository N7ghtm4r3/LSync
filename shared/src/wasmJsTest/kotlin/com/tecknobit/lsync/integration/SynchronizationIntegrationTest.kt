package com.tecknobit.lsync.integration

import kotlin.test.Test

class SynchronizationIntegrationTest : SynchronizationIntegrationScenarios() {
    @Test
    fun firstSynchronizationCopiesRealFilesAndCreatesMatchingHistory() =
        firstSynchronizationCopiesRealFilesAndPersistsItsResult()
}
