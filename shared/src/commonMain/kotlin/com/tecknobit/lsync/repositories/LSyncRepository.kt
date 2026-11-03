@file:OptIn(ExperimentalUuidApi::class)

package com.tecknobit.lsync.repositories

import com.tecknobit.LSyncDatabase
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.equinoxcore.annotations.Wrapper
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.database.SelectSync
import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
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
                id = lSync.id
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
                id = lSync.id,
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
                ignoredFiles = raw.ignoredFiles
            ),
            diff = LSync.SyncDiff(
                addedFiles = raw.diffAddedFiles,
                removedFiles = raw.diffRemovedFiles,
                overwrittenFile = raw.statsOverwrittenFile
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

    suspend fun saveSync(
        lSync: LSync,
    ) {
        val syncId = generateId()

        DatabaseManager.mutateDatabase { database ->
            val synchronizationQueries = database.synchronizationQueries

            database.transaction {
                synchronizationQueries.saveSync(
                    id = syncId,
                    type = lSync.type,
                    timestamp = TimeFormatter.currentTimestamp()
                )

                val (sourceDeviceId, destinationDeviceId) = saveSyncDevices(
                    database = database,
                    syncId = syncId,
                    sourceDevice = lSync.sourceDevice,
                    destinationDevice = lSync.destinationDevice
                )

                val statsId = saveSyncStats(
                    database = database,
                    syncId = syncId,
                    stats = lSync.stats
                )

                val diffId = saveSyncDiff(
                    database = database,
                    syncId = syncId,
                    diff = lSync.diff
                )

                synchronizationQueries.attachExtraSyncInfo(
                    sourceDeviceId = sourceDeviceId,
                    destinationDeviceId = destinationDeviceId,
                    statsId = statsId,
                    diffId = diffId,
                    syncId = syncId
                )
            }
        }
    }

    private suspend fun saveSyncDevices(
        database: LSyncDatabase,
        syncId: String,
        sourceDevice: LSync.SyncDevice,
        destinationDevice: LSync.SyncDevice,
    ): Pair<String, String> {
        val deviceQueries = database.syncDeviceQueries

        val sourceDeviceId = generateId()
        val destinationDeviceId = generateId()
        deviceQueries.saveSyncDevices(
            sourceId = sourceDeviceId,
            syncId = syncId,
            sourceName = sourceDevice.deviceName,
            sourceFolder = sourceDevice.folder,
            sourceType = sourceDevice.type,
            destinationId = destinationDeviceId,
            destinationName = destinationDevice.deviceName,
            destinationFolder = destinationDevice.folder,
            destinationType = destinationDevice.type
        )

        return sourceDeviceId to destinationDeviceId
    }

    private suspend fun saveSyncStats(
        database: LSyncDatabase,
        syncId: String,
        stats: LSync.SyncStats,
    ): String {
        val statsQueries = database.syncStatsQueries

        val statsId = generateId()
        statsQueries.saveStats(
            id = statsId,
            syncId = syncId,
            duration = stats.duration,
            size = stats.size,
            ignoredFiles = stats.ignoredFiles
        )

        return statsId
    }

    private suspend fun saveSyncDiff(
        database: LSyncDatabase,
        syncId: String,
        diff: LSync.SyncDiff,
    ): String {
        val diffQueries = database.syncDiffQueries

        val diffId = generateId()
        diffQueries.saveDiff(
            id = diffId,
            syncId = syncId,
            addedFiles = diff.addedFiles,
            removedFiles = diff.removedFiles,
            overwrittenFile = diff.overwrittenFile
        )

        return diffId
    }

    @Returner
    private fun generateId(): String {
        return Uuid.generateV7().toHexString()
    }

}