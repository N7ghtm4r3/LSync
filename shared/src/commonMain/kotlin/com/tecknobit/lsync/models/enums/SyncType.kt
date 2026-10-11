package com.tecknobit.lsync.models.enums

import kotlinx.serialization.Serializable

@Serializable
enum class SyncType {

    SOURCE,

    DESTINATION,

    INTERNAL,

    ALL

}