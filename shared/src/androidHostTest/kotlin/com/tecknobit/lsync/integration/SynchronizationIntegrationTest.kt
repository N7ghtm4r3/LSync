package com.tecknobit.lsync.integration

import com.tecknobit.equinoxcore.utilities.AppContext
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [35])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class SynchronizationIntegrationTest : SynchronizationIntegrationScenarios() {
    @Before
    fun initializeApplicationContext() {
        AppContext.setUp(RuntimeEnvironment.getApplication())
    }

    @Test
    fun firstSynchronizationCopiesRealFilesAndCreatesMatchingHistory() {
        firstSynchronizationCopiesRealFilesAndPersistsItsResult()
    }

    @Test
    fun synchronizationUpdatesChangedFilesPreservesIdenticalFilesAndRemovesObsoleteFiles() {
        synchronizeMixedDestinationAndPersistItsDiff()
    }

    @Test
    fun repeatedAlignedSynchronizationResetsCountersAndCreatesSeparateHistoryRecords() {
        repeatAlignedSynchronizationWithoutAccumulatingCounters()
    }

    @Test
    fun disabledPreferencesPreserveChangedAndObsoleteDestinationFiles() {
        preserveChangedAndObsoleteFilesWithBothPreferencesDisabled()
    }

    @Test
    fun overwritePreferenceUpdatesChangedFilesAndKeepsObsoleteFiles() {
        overwriteChangedFilesWithoutDeletingObsoleteFiles()
    }

    @Test
    fun deletionPreferenceRemovesObsoleteFilesAndPreservesChangedFiles() {
        deleteObsoleteFilesWithoutOverwritingChangedFiles()
    }

    @Test
    fun enabledPreferencesOverwriteChangedFilesAndRemoveObsoleteFiles() {
        overwriteChangedFilesAndDeleteObsoleteFiles()
    }
}
