@file:OptIn(ExperimentalUuidApi::class)

package com.tecknobit.lsync.repositories

import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.equinoxcore.annotations.Wrapper
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSync.SyncStats
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import kotlin.random.Random
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

object LSyncRepository {

    @Wrapper
    suspend fun retrieveLSyncHistory(
        page: Int = PaginatedResponse.DEFAULT_PAGE,
        query: String = "",
        type: SyncType = SyncType.ALL,
        timeRange: TimeRange = TimeRange.ALL,
    ): PaginatedResponse<LSyncHistoryRecord> {
        return retrieveLSyncHistoryRecords(
            page = page,
            query = query,
            type = type,
            timeRange = timeRange
        )
    }

    @Wrapper
    suspend fun retrievePreviousSyncs(
        page: Int = PaginatedResponse.DEFAULT_PAGE,
        lSync: LSync,
        query: String = "",
        type: SyncType = SyncType.ALL,
        timeRange: TimeRange = TimeRange.ALL,
    ): PaginatedResponse<LSyncHistoryRecord> {
        val totalSyncs = DatabaseManager.queryDatabase { database ->
            val queries = database.synchronizationQueries
            val queriedTotal = queries.countTotalHistoryForASyncRecords(
                destinationName = lSync.destinationDevice.deviceName,
                sourceName = lSync.sourceDevice.deviceName,
                type = type.name,
                name = query,
                fromTimeRange = timeRange.millis,
            )

            queriedTotal.executeAsOne()
        }

        val syncRecords = DatabaseManager.queryDatabase { database ->
            val queries = database.synchronizationQueries
            val queriedResult = queries.selectHistoryForASync(
                destinationName = lSync.destinationDevice.deviceName,
                sourceName = lSync.sourceDevice.deviceName,
                type = type.name,
                name = query,
                fromTimeRange = timeRange.millis,
                page = page.toLong(),
                pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE.toLong(),
                mapper = {
                        id, type, timestamp, destinationId, destinationName, destinationFolder,
                        destinationType, sourceId, sourceName, sourceFolder, sourceType,
                    ->

                    toLSyncHistoryRecord(
                        id = id,
                        type = type,
                        timestamp = timestamp,
                        destinationId = destinationId,
                        destinationName = destinationName,
                        destinationFolder = destinationFolder,
                        destinationType = destinationType,
                        sourceId = sourceId,
                        sourceName = sourceName,
                        sourceFolder = sourceFolder,
                        sourceType = sourceType
                    )
                }
            )

            queriedResult.executeAsList()
        }

        return PaginatedResponse(
            data = syncRecords,
            page = page,
            pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE,
            totalDataCount = totalSyncs
        )
    }

    private suspend fun retrieveLSyncHistoryRecords(
        page: Int = PaginatedResponse.DEFAULT_PAGE,
        query: String = "",
        type: SyncType = SyncType.ALL,
        timeRange: TimeRange = TimeRange.ALL,
    ): PaginatedResponse<LSyncHistoryRecord> {
        val totalHistoryRecords = DatabaseManager.queryDatabase { database ->
            val queries = database.synchronizationQueries
            val queriedTotal = queries.countTotalHistoryRecords(
                type = type.name,
                name = query,
                fromTimeRange = timeRange.millis
            )

            queriedTotal.executeAsOne()
        }

        val historyRecords = DatabaseManager.queryDatabase { database ->
            val queries = database.synchronizationQueries
            val queriedResult = queries.selectHistory(
                type = type.name,
                name = query,
                fromTimeRange = timeRange.millis,
                page = page.toLong(),
                pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE.toLong(),
                mapper = {
                        id, type, timestamp, destinationId, destinationName, destinationFolder,
                        destinationType, sourceId, sourceName, sourceFolder, sourceType,
                    ->

                    toLSyncHistoryRecord(
                        id = id,
                        type = type,
                        timestamp = timestamp,
                        destinationId = destinationId,
                        destinationName = destinationName,
                        destinationFolder = destinationFolder,
                        destinationType = destinationType,
                        sourceId = sourceId,
                        sourceName = sourceName,
                        sourceFolder = sourceFolder,
                        sourceType = sourceType
                    )
                }
            )

            queriedResult.executeAsList()
        }

        return PaginatedResponse(
            data = historyRecords,
            page = page,
            pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE,
            totalDataCount = totalHistoryRecords
        )
    }

    @Returner
    private fun toLSyncHistoryRecord(
        id: String,
        type: SyncType,
        timestamp: Long,
        destinationId: String,
        destinationName: String,
        destinationFolder: String,
        destinationType: DeviceType,
        sourceId: String,
        sourceName: String,
        sourceFolder: String,
        sourceType: DeviceType,
    ): LSyncHistoryRecord {
        return LSyncHistoryRecord(
            id = id,
            destinationDevice = LSync.SyncDevice(
                deviceId = destinationId,
                deviceName = destinationName,
                folder = destinationFolder,
                type = destinationType
            ),
            sourceDevice = LSync.SyncDevice(
                deviceId = sourceId,
                deviceName = sourceName,
                folder = sourceFolder,
                type = sourceType
            ),
            type = type,
            timestamp = timestamp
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
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)],
                deviceId = Uuid.random().toHexString(),
            ),
            destinationDevice = LSync.SyncDevice(
                deviceName = "DestinationDevice",
                folder = "dest folder",
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)],
                deviceId = Uuid.random().toHexString(),
            ),
            stats = SyncStats(
                duration = Random.nextLong(1000),
                size = Random.nextLong(10000000000),
                overwrittenFile = Random.nextLong(10000),
            ),
            diff = LSync.SyncDiff(
                addedFiles = Random.nextLong(10000),
                removedFiles = Random.nextLong(10000),
            ),
            timestamp = TimeFormatter.currentTimestamp(),
        )
    }

}