package com.tecknobit.lsync.ui.screens.home.filters

import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange

data class PreviousLSyncFilters(
    var query: String = "",
    var type: SyncType = SyncType.ALL,
    var timeRange: TimeRange = TimeRange.ALL,
) {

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