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
    val timestamp: Long
) {

    data class SyncDevice(
        val deviceName: String,
        val folder: String,
        val type: DeviceType
    )

    val targetDevice = when (type) {
        SOURCE -> destinationDevice

        else -> sourceDevice
    }

}