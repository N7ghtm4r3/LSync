package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.LSync.SyncDevice
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import kotlinx.serialization.Serializable

@Serializable
data class LSyncHistoryRecord(
    val id: String,
    val destinationDevice: SyncDevice,
    val sourceDevice: SyncDevice,
    val type: SyncType,
    val timestamp: Long,
) {

    val targetDevice = when (type) {
        SOURCE -> destinationDevice

        else -> sourceDevice
    }

}