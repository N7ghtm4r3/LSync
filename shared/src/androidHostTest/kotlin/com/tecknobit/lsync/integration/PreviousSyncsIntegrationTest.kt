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
class PreviousSyncsIntegrationTest : PreviousSyncsIntegrationScenarios() {
    @Before
    fun initializeApplicationContext() {
        AppContext.setUp(RuntimeEnvironment.getApplication())
    }

    @Test
    fun previousHistoryIncludesMatchingPairsAndExcludesPartialOrReversedPairs() {
        retrieveHistoryOnlyForTheSelectedDevicePair()
    }

    @Test
    fun previousHistoryFiltersAndPaginatesOnlyMatchingSourceRecords() {
        filterAndPaginatePreviousSyncsForTheSelectedPair()
    }

    @Test
    fun previousInternalHistoryFiltersAndPaginatesRecordsWithMatchingDeviceNames() {
        filterAndPaginatePreviousInternalSyncsWithMatchingDeviceNames()
    }
}
