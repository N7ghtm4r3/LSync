package com.tecknobit.lsync.repositories

import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSync.SyncStats
import com.tecknobit.lsync.models.enums.DeviceType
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
            data = List(Random.nextInt(100)) {
                LSync(
                    id = Uuid.random().toHexString(),
                    type = SyncType.entries[Random.nextInt(SyncType.entries.size)],
                    sourceDevice = LSync.SyncDevice(
                        deviceName = "SourceDevice $it",
                        folder = "source folder",
                        type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
                    ),
                    destinationDevice = LSync.SyncDevice(
                        deviceName = "DestinationDevice $it",
                        folder = "dest folder",
                        type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
                    ),
                    stats = SyncStats(
                        duration = Random.nextLong(1000),
                        size = Random.nextLong(10000000000)
                    ),
                    diff = LSync.SyncDiff(
                        addedFiles = Random.nextLong(10000),
                        removedFiles = Random.nextLong(10000),
                        overwrittenFile = Random.nextLong(10000),
                    ),
                    timestamp = TimeFormatter.currentTimestamp()
                )
            }.filter { it.targetDevice.deviceName.contains(query) || query.isBlank() }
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
            sourceDevice = LSync.SyncDevice(
                deviceName = "SourceDevice",
                folder = "source folder",
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
            ),
            destinationDevice = LSync.SyncDevice(
                deviceName = "DestinationDevice",
                folder = "dest folder",
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
            ),
            stats = SyncStats(
                duration = Random.nextLong(1000),
                size = Random.nextLong(10000000000),
            ),
            diff = LSync.SyncDiff(
                addedFiles = Random.nextLong(10000),
                removedFiles = Random.nextLong(10000),
                overwrittenFile = Random.nextLong(10000),
            ),
            timestamp = TimeFormatter.currentTimestamp(),
        )
    }

}