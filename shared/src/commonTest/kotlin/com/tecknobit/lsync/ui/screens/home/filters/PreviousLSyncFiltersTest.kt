package com.tecknobit.lsync.ui.screens.home.filters

import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PreviousLSyncFiltersTest {
    @Test
    fun replacingDeviceSearchKeepsTheSelectedTypeAndTimeRange() {
        val filters = PreviousLSyncFilters("MacBook", SyncType.SOURCE, TimeRange.LAST_WEEK)

        assertTrue(filters.updateFilters(query = "iPhone"))

        assertEquals(PreviousLSyncFilters("iPhone", SyncType.SOURCE, TimeRange.LAST_WEEK), filters)
    }

    @Test
    fun selectingDeviceTypeKeepsTheSearchAndTimeRange() {
        val filters = PreviousLSyncFilters("MacBook", SyncType.ALL, TimeRange.LAST_MONTH)

        assertTrue(filters.updateFilters(type = SyncType.DESTINATION))

        assertEquals(PreviousLSyncFilters("MacBook", SyncType.DESTINATION, TimeRange.LAST_MONTH), filters)
    }

    @Test
    fun selectingTimeRangeKeepsTheSearchAndDeviceType() {
        val filters = PreviousLSyncFilters("MacBook", SyncType.SOURCE, TimeRange.ALL)

        assertTrue(filters.updateFilters(timeRange = TimeRange.TODAY))

        assertEquals(PreviousLSyncFilters("MacBook", SyncType.SOURCE, TimeRange.TODAY), filters)
    }

    @Test
    fun clearingDeviceSearchKeepsTheSelectedFilters() {
        val filters = PreviousLSyncFilters("MacBook", SyncType.DESTINATION, TimeRange.LAST_WEEK)

        assertTrue(filters.updateFilters(query = ""))

        assertEquals(PreviousLSyncFilters("", SyncType.DESTINATION, TimeRange.LAST_WEEK), filters)
    }

    @Test
    fun resettingBothFiltersKeepsTheDeviceSearch() {
        val filters = PreviousLSyncFilters("MacBook", SyncType.SOURCE, TimeRange.TODAY)

        assertTrue(filters.updateFilters(type = SyncType.ALL, timeRange = TimeRange.ALL))

        assertEquals(PreviousLSyncFilters("MacBook", SyncType.ALL, TimeRange.ALL), filters)
    }

    @Test
    fun reapplyingTheCurrentSearchAndFiltersDoesNotRequestAnotherRefresh() {
        val filters = PreviousLSyncFilters("MacBook", SyncType.SOURCE, TimeRange.TODAY)

        assertFalse(filters.updateFilters(query = "MacBook", type = SyncType.SOURCE, timeRange = TimeRange.TODAY))

        assertEquals(PreviousLSyncFilters("MacBook", SyncType.SOURCE, TimeRange.TODAY), filters)
    }

    @Test
    fun applyingACompleteSelectionRequestsARefreshWithAllNewValues() {
        val filters = PreviousLSyncFilters()

        assertTrue(filters.updateFilters(query = "iPhone", type = SyncType.DESTINATION, timeRange = TimeRange.LAST_YEAR))

        assertEquals(PreviousLSyncFilters("iPhone", SyncType.DESTINATION, TimeRange.LAST_YEAR), filters)
    }
    @Test
    fun selectingInternalTypeKeepsTheSearchAndTimeRange() {
        val filters = PreviousLSyncFilters("Local device", SyncType.ALL, TimeRange.LAST_WEEK)

        assertTrue(filters.updateFilters(type = SyncType.INTERNAL))

        assertEquals(PreviousLSyncFilters("Local device", SyncType.INTERNAL, TimeRange.LAST_WEEK), filters)
    }

    @Test
    fun reapplyingInternalTypeDoesNotRequestAnotherRefresh() {
        val filters = PreviousLSyncFilters("Local device", SyncType.INTERNAL, TimeRange.TODAY)

        assertFalse(filters.updateFilters(type = SyncType.INTERNAL))

        assertEquals(PreviousLSyncFilters("Local device", SyncType.INTERNAL, TimeRange.TODAY), filters)
    }
}
