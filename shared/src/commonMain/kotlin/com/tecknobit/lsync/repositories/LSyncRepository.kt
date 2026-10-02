@file:OptIn(ExperimentalUuidApi::class)

package com.tecknobit.lsync.repositories

import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.equinoxcore.annotations.Wrapper
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.database.SelectSync
import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import kotlin.uuid.ExperimentalUuidApi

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

    suspend fun retrieveLSync(
        lSyncId: String,
    ): LSync {
        val sync = DatabaseManager.queryDatabase { database ->
            val queries = database.synchronizationQueries
            val queriedResult = queries.selectSync(
                syncId = lSyncId
            )

            queriedResult.executeAsOne()
        }

        return toLSync(
            raw = sync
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
            destinationDevice = toSyncDevice(
                deviceId = destinationId,
                deviceName = destinationName,
                folder = destinationFolder,
                type = destinationType
            ),
            sourceDevice = toSyncDevice(
                deviceId = sourceId,
                deviceName = sourceName,
                folder = sourceFolder,
                type = sourceType
            ),
            type = type,
            timestamp = timestamp
        )
    }

    @Returner
    private fun toLSync(
        raw: SelectSync,
    ): LSync {
        return LSync(
            id = raw.id,
            destinationDevice = toSyncDevice(
                deviceId = raw.destinationId,
                deviceName = raw.destinationName,
                folder = raw.destinationFolder,
                type = raw.destinationType
            ),
            sourceDevice = toSyncDevice(
                deviceId = raw.sourceId,
                deviceName = raw.sourceName,
                folder = raw.sourceFolder,
                type = raw.sourceType
            ),
            type = raw.type,
            stats = LSync.SyncStats(
                duration = raw.statsDuration,
                size = raw.statsSize,
                overwrittenFile = raw.statsOverwrittenFile
            ),
            diff = LSync.SyncDiff(
                addedFiles = raw.diffAddedFiles,
                removedFiles = raw.diffRemovedFiles
            ),
            timestamp = raw.timestamp
        )
    }

    @Returner
    private fun toSyncDevice(
        deviceId: String,
        deviceName: String,
        folder: String,
        type: DeviceType,
    ): LSync.SyncDevice {
        return LSync.SyncDevice(
            deviceId = deviceId,
            deviceName = deviceName,
            folder = folder,
            type = type
        )
    }

}