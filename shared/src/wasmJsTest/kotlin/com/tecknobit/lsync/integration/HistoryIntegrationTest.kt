package com.tecknobit.lsync.integration

import kotlin.test.Test

class HistoryIntegrationTest : HistoryIntegrationScenarios() {
    @Test
    fun searchMatchesSourceOrDestinationAndTypeFilterExcludesOtherRecords() =
        searchHistoryByEitherDeviceAndFilterByType()

    @Test
    fun historyPaginationKeepsAllMatchingRecordsWithoutDuplicates() =
        browseHistoryPagesWithoutDuplicatesOrMissingRecords()

    @Test
    fun selectedHistoryReturnsTheCorrectPersistedDevicesStatisticsAndDiff() =
        selectHistoryAndReadItsPersistedDetails()

    @Test
    fun internalHistoryFiltersAndPaginatesRecordsWithMatchingDeviceNames() =
        filterAndPaginateInternalHistoryWithMatchingDeviceNames()
}
