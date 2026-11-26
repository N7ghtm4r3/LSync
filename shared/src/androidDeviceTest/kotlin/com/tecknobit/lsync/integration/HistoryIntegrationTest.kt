package com.tecknobit.lsync.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tecknobit.equinoxcore.utilities.AppContext
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryIntegrationTest : HistoryIntegrationScenarios() {
    @Before
    fun initializeApplicationContext() {
        AppContext.setUp(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext)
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
