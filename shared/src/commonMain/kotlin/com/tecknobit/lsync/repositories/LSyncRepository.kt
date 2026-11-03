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

/**
 * The `LSyncRepository` object allows to retrieve and persist local synchronization records
 *
 * @author N7ghtm4r3 - Tecknobit
 */
object LSyncRepository {

    /**
     * Method used to retrieve a filtered page of synchronization history
     *
     * Records are ordered from newest to oldest. The result includes the total matching count and uses
     * [PaginatedResponse.DEFAULT_PAGE_SIZE]
     *
     * @param page The zero-based page index
     * @param query The SQL `LIKE` pattern matched within source or destination device names; an empty value
     *     matches all names
     * @param type The synchronization role to include, or [SyncType.ALL] for every role
     * @param timeRange The rolling time window applied to synchronization timestamps
     *
     * @return the matching history page as [PaginatedResponse] of [LSyncHistoryRecord]
     */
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

    /**
     * Method used to retrieve a filtered history page for the same source and destination device names
     *
     * Matching uses the device names in [lSync]. Records are ordered from newest to oldest and exclude
     * the supplied synchronization by its identifier
     *
     * @param page The zero-based page index
     * @param lSync The synchronization providing the source and destination names and the identifier to exclude
     * @param query The SQL `LIKE` pattern matched within source or destination device names; an empty value
     *     matches all names
     * @param type The synchronization role to include, or [SyncType.ALL] for every role
     * @param timeRange The rolling time window applied to synchronization timestamps
     *
     * @return the matching history page as [PaginatedResponse] of [LSyncHistoryRecord]
     */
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

    /**
     * Method used to retrieve a filtered page of synchronization history
     *
     * Records are ordered from newest to oldest. The result includes the total matching count and uses
     * [PaginatedResponse.DEFAULT_PAGE_SIZE]
     *
     * @param page The zero-based page index
     * @param query The SQL `LIKE` pattern matched within source or destination device names; an empty value
     *     matches all names
     * @param type The synchronization role to include, or [SyncType.ALL] for every role
     * @param timeRange The rolling time window applied to synchronization timestamps
     *
     * @return the matching history page as [PaginatedResponse] of [LSyncHistoryRecord]
     */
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

    /**
     * Method used to retrieve the complete details of a stored synchronization
     *
     * @param lSyncId The identifier of the stored synchronization
     *
     * @return the synchronization with its devices, statistics, and file changes as [LSync]
     */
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

    /**
     * Method used to assemble a synchronization history record from database values
     *
     * @param id The synchronization identifier
     * @param type The synchronization role
     * @param timestamp The record timestamp in milliseconds since the Unix epoch
     * @param destinationId The destination device record identifier
     * @param destinationName The destination device name
     * @param destinationFolder The destination folder path
     * @param destinationType The destination platform category
     * @param sourceId The source device record identifier
     * @param sourceName The source device name
     * @param sourceFolder The source folder path
     * @param sourceType The source platform category
     *
     * @return the assembled history record as [LSyncHistoryRecord]
     */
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

    /**
     * Method used to map a detailed database result to a synchronization model
     *
     * @param raw The database result containing devices, statistics, and file changes
     *
     * @return the mapped synchronization as [LSync]
     */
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

    /**
     * Method used to assemble a synchronization device from database values
     *
     * @param deviceId The device record identifier
     * @param deviceName The device name
     * @param folder The synchronization folder path
     * @param type The platform category of the device
     *
     * @return the assembled device as [LSync.SyncDevice]
     */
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

    /**
     * Method used to persist a synchronization and its associated device, statistics, and file-change records
     *
     * All records are saved in one transaction. New identifiers and the save-time timestamp are generated for
     * storage; the supplied model remains unchanged
     *
     * @param lSync The synchronization details to persist
     */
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

    /**
     * Method used to persist the source and destination devices for a synchronization
     *
     * @param database The database used by the surrounding save transaction
     * @param syncId The identifier of the synchronization owning the device records
     * @param sourceDevice The source device details
     * @param destinationDevice The destination device details
     *
     * @return the generated source and destination record identifiers, in that order, as [Pair] of [String]
     *     and [String]
     */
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

    /**
     * Method used to persist the statistics associated with a synchronization
     *
     * @param database The database used by the surrounding save transaction
     * @param syncId The identifier of the synchronization owning the statistics
     * @param stats The synchronization statistics to persist
     *
     * @return the generated statistics record identifier as [String]
     */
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

    /**
     * Method used to persist the file changes associated with a synchronization
     *
     * @param database The database used by the surrounding save transaction
     * @param syncId The identifier of the synchronization owning the file changes
     * @param diff The file-change counts to persist
     *
     * @return the generated file-change record identifier as [String]
     */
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

    /**
     * Method used to generate a hexadecimal version-7 UUID for a database record
     *
     * @return the generated record identifier as [String]
     */
    @Returner
    private fun generateId(): String {
        return Uuid.generateV7().toHexString()
    }

}