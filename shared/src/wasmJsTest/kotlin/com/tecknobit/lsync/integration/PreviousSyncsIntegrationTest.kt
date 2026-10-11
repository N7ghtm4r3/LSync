package com.tecknobit.lsync.integration

import kotlin.test.Test

class PreviousSyncsIntegrationTest : PreviousSyncsIntegrationScenarios() {
    @Test
    fun previousHistoryIncludesMatchingPairsAndExcludesPartialOrReversedPairs() =
        retrieveHistoryOnlyForTheSelectedDevicePair()

    @Test
    fun previousHistoryFiltersAndPaginatesOnlyMatchingSourceRecords() =
        filterAndPaginatePreviousSyncsForTheSelectedPair()

    @Test
    fun previousInternalHistoryFiltersAndPaginatesRecordsWithMatchingDeviceNames() =
        filterAndPaginatePreviousInternalSyncsWithMatchingDeviceNames()
}
