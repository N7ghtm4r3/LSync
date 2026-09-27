package com.tecknobit.lsync.repositories

import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import kotlin.random.Random
import kotlin.uuid.Uuid

object LSyncRepository {

    suspend fun retrieveLSyncList(
        page: Int,
        query: String = "",
        type: SyncType? = SyncType.ALL,
        timeRange: TimeRange? = TimeRange.ALL
    ): PaginatedResponse<LSync> {
        return PaginatedResponse(
            data = List(Random.nextInt(5)) {
                LSync(
                    id = Uuid.random().toHexString(),
                    type = SyncType.entries[Random.nextInt(SyncType.entries.size)],
                    sourceDevice = "SourceDevice $it",
                    destinationDevice = "DestinationDevice",
                    timestamp = TimeFormatter.currentTimestamp()
                )
            }.filter { it.targetDevice.contains(query) || query.isBlank() }
                .filter { type == null || type == SyncType.ALL || it.type == type }
                .filter { timeRange == null || (TimeFormatter.currentTimestamp() - it.timestamp) >= timeRange.millis },
            page = 1,
            pageSize = 10,
            isLastPage = false
        )
    }

    suspend fun retrieveLSync(
        lSyncId: String
    ): LSync {
        return LSync(
            id = lSyncId,
            type = SyncType.entries[Random.nextInt(SyncType.entries.size)],
            sourceDevice = "SourceDevice",
            destinationDevice = "DestinationDevice",
            timestamp = TimeFormatter.currentTimestamp()
        )
    }

}