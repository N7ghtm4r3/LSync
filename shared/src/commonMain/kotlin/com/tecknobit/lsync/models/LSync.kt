package com.tecknobit.lsync.models

import kotlinx.serialization.Serializable

@Serializable
data class LSync(
    val id: String,
    val destinationDevice: String,
    val sourceDevice: String,
    val type: LSyncType
)