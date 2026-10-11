package com.tecknobit.lsync.models.enums

import kotlinx.serialization.Serializable

/**
 * The `SyncType` enum is useful to represent a synchronization role or select every role in history filters
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @since 1.0.0
 */
@Serializable
enum class SyncType {

    /**
     * `SOURCE` the source role of a synchronization
     */
    SOURCE,

    /**
     * `DESTINATION` the destination role of a synchronization
     */
    DESTINATION,

    /**
     * `INTERNAL` the synchronization classification used when both folder paths pass the platform open check
     */
    INTERNAL,

    /**
     * `ALL` the filter value used to include every synchronization role
     */
    ALL

}