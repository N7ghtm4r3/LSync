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

    @Test
    fun disabledPreferencesPreserveChangedAndObsoleteDestinationFiles() =
        preserveChangedAndObsoleteFilesWithBothPreferencesDisabled()

    @Test
    fun overwritePreferenceUpdatesChangedFilesAndKeepsObsoleteFiles() =
        overwriteChangedFilesWithoutDeletingObsoleteFiles()

    @Test
    fun deletionPreferenceRemovesObsoleteFilesAndPreservesChangedFiles() =
        deleteObsoleteFilesWithoutOverwritingChangedFiles()

    @Test
    fun enabledPreferencesOverwriteChangedFilesAndRemoveObsoleteFiles() =
        overwriteChangedFilesAndDeleteObsoleteFiles()
}
