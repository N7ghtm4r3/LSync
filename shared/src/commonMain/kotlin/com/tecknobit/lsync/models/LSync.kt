package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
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

    @Serializable
    data class SyncDevice(
        val deviceName: String,
        val folder: String,
        val type: DeviceType
    )

    @Serializable
    data class SyncStats(
        val duration: Long,
        val size: Long
    )

    @Serializable
    data class SyncDiff(
        val addedFiles: Long,
        val removedFiles: Long,
        val overwrittenFile: Long
    ) {

        val totalInFiles = addedFiles + overwrittenFile

        val totalFiles = totalInFiles + removedFiles

    }

    val targetDevice = when (type) {
        SOURCE -> destinationDevice

        else -> sourceDevice
    }

}