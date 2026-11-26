package com.tecknobit.lsync.ui.screens.home.filters

import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange

/**
 * The `PreviousLSyncFilters` class is useful to hold the current synchronization history filters
 *
 * @property query The text used to match source or destination device names; an empty value matches all names
 * @property type The synchronization role to include; [SyncType.ALL] includes every role
 * @property timeRange The rolling time window to include; [TimeRange.ALL] includes the complete history
 *
 * @author N7ghtm4r3 - Tecknobit
 */
data class PreviousLSyncFilters(
    var query: String = "",
    var type: SyncType = SyncType.ALL,
    var timeRange: TimeRange = TimeRange.ALL,
) {

    /**
     * Method used to update the supplied synchronization history filters
     *
     * A `null` argument preserves the corresponding filter. Supplying the current value
     * does not count as a change
     *
     * @param query The device-name query to apply, or `null` to preserve the current query
     * @param type The synchronization role to apply, or `null` to preserve the current role
     * @param timeRange The time window to apply, or `null` to preserve the current window
     *
     * @return whether at least one filter changed as [Boolean]
     */
    fun updateFilters(
        query: String? = null,
        type: SyncType? = null,
        timeRange: TimeRange? = null
    ): Boolean {
        var filtersUpdated = false

        if (query != null && query != this.query) {
            this.query = query
            filtersUpdated = true
        }

        if (type != null && type != this.type) {
            this.type = type
            filtersUpdated = true
        }

        if (timeRange != null && timeRange != this.timeRange) {
            this.timeRange = timeRange
            filtersUpdated = true
        }

        return filtersUpdated
    }

}