package com.tecknobit.lsync.integration

import kotlin.test.Test

class SynchronizationIntegrationTest : SynchronizationIntegrationScenarios() {
    @Test
    fun firstSynchronizationCopiesRealFilesAndCreatesMatchingHistory() =
        firstSynchronizationCopiesRealFilesAndPersistsItsResult()

    @Test
    fun synchronizationUpdatesChangedFilesPreservesIdenticalFilesAndRemovesObsoleteFiles() =
        synchronizeMixedDestinationAndPersistItsDiff()

    @Test
    fun repeatedAlignedSynchronizationResetsCountersAndCreatesSeparateHistoryRecords() =
        repeatAlignedSynchronizationWithoutAccumulatingCounters()
}
