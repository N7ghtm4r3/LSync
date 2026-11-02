package com.tecknobit.lsync.integration

import kotlin.test.Test

class SynchronizationIntegrationTest : SynchronizationIntegrationScenarios() {
    @Test
    fun firstSynchronizationCopiesRealFilesAndCreatesMatchingHistory() =
        firstSynchronizationCopiesRealFilesAndPersistsItsResult()

    @Test
    fun synchronizationOverwritesExistingFilesAndCountsRemovedFilesAndDirectories() =
        synchronizeMixedDestinationAndPersistItsDiff()

    @Test
    fun repeatedAlignedSynchronizationResetsCountersAndCreatesSeparateHistoryRecords() =
        repeatAlignedSynchronizationWithoutAccumulatingCounters()

    @Test
    fun disabledPreferencesPreserveChangedAndObsoleteDestinationFiles() =
        preserveChangedAndObsoleteFilesWithBothPreferencesDisabled()

    @Test
    fun overwritePreferenceReplacesChangedAndIdenticalFilesAndKeepsObsoleteFiles() =
        overwriteChangedFilesWithoutDeletingObsoleteFiles()

    @Test
    fun deletionPreferenceRemovesObsoleteFilesAndPreservesChangedFiles() =
        deleteObsoleteFilesWithoutOverwritingChangedFiles()

    @Test
    fun enabledPreferencesOverwriteExistingFilesAndRemoveObsoleteEntries() =
        overwriteChangedFilesAndDeleteObsoleteFiles()
}
