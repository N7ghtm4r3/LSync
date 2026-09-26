package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import kotlinx.serialization.Serializable

@Serializable
data class LSync(
    val id: String,
    val destinationDevice: String,
    val sourceDevice: String,
    val type: SyncType,
    val timestamp: Long
) {

    val targetDevice = when (type) {
        SOURCE -> destinationDevice
        DESTINATION -> sourceDevice
    }

}