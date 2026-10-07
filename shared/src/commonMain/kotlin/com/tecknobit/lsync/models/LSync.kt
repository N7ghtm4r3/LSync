package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import kotlinx.serialization.Serializable

@Serializable
data class LSync(
    val id: String,
    val destinationDevice: SyncDevice,
    val sourceDevice: SyncDevice,
    val type: SyncType,
    val stats: SyncStats,
    val diff: SyncDiff,
    val timestamp: Long
) {

    constructor(
        destinationDevice: SyncDevice,
        sourceDevice: SyncDevice,
        type: SyncType,
        stats: SyncStats,
        diff: SyncDiff,
    ) : this(
        id = "",
        destinationDevice = destinationDevice,
        sourceDevice = sourceDevice,
        type = type,
        stats = stats,
        diff = diff,
        timestamp = 0
    )

    @Serializable
    data class SyncDevice(
        val deviceId: String,
        val deviceName: String,
        val folder: String,
        val type: DeviceType,
    )

    @Serializable
    data class SyncStats(
        val duration: Long,
        val size: Long,
        val ignoredFiles: Long
    )

    @Serializable
    data class SyncDiff(
        val addedFiles: Long,
        val removedFiles: Long,
        val overwrittenFile: Long
    ) {

        val totalFiles = addedFiles + removedFiles + overwrittenFile

    }

}