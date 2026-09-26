package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.SyncType
import kotlinx.serialization.Serializable

@Serializable
data class LSync(
    val id: String,
    val destinationDevice: String,
    val sourceDevice: String,
    val type: SyncType
)