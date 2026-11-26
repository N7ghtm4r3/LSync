package com.tecknobit.lsync.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tecknobit.equinoxcore.utilities.AppContext
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SynchronizationIntegrationTest : SynchronizationIntegrationScenarios() {
    @Before
    fun initializeApplicationContext() {
        AppContext.setUp(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext)
    }

    @Test
    fun firstSynchronizationCopiesRealFilesAndCreatesMatchingHistory() {
        firstSynchronizationCopiesRealFilesAndPersistsItsResult()
    }

    @Test
    fun synchronizationOverwritesExistingFilesAndCountsRemovedFilesAndDirectories() {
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
    fun overwritePreferenceReplacesChangedAndIdenticalFilesAndKeepsObsoleteFiles() {
        overwriteChangedFilesWithoutDeletingObsoleteFiles()
    }

    @Test
    fun deletionPreferenceRemovesObsoleteFilesAndPreservesChangedFiles() {
        deleteObsoleteFilesWithoutOverwritingChangedFiles()
    }

    @Test
    fun enabledPreferencesOverwriteExistingFilesAndRemoveObsoleteEntries() {
        overwriteChangedFilesAndDeleteObsoleteFiles()
    }
}
