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
class HistoryIntegrationTest : HistoryIntegrationScenarios() {
    @Before
    fun initializeApplicationContext() {
        AppContext.setUp(RuntimeEnvironment.getApplication())
    }

    @Test
    fun searchMatchesSourceOrDestinationAndTypeFilterExcludesOtherRecords() {
        searchHistoryByEitherDeviceAndFilterByType()
    }

    @Test
    fun historyPaginationKeepsAllMatchingRecordsWithoutDuplicates() {
        browseHistoryPagesWithoutDuplicatesOrMissingRecords()
    }

    @Test
    fun selectedHistoryReturnsTheCorrectPersistedDevicesStatisticsAndDiff() {
        selectHistoryAndReadItsPersistedDetails()
    }

    @Test
    fun internalHistoryFiltersAndPaginatesRecordsWithMatchingDeviceNames() {
        filterAndPaginateInternalHistoryWithMatchingDeviceNames()
    }
}
