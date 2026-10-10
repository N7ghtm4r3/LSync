package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.LSync.SyncDevice
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import kotlinx.serialization.Serializable

/**
 * The `LSyncHistoryRecord` class is useful to represent a synchronization in the history
 * without its detailed statistics and file changes
 *
 * @property id The identifier used to retrieve the complete synchronization record
 * @property destinationDevice The device and folder receiving the synchronized files
 * @property sourceDevice The device and folder providing the files to synchronize
 * @property type The synchronization role used to select the device displayed in the history
 * @property timestamp The timestamp of the synchronization record in milliseconds since the Unix epoch
 *
 * @author N7ghtm4r3 - Tecknobit
 */
@Serializable
data class LSyncHistoryRecord(
    val id: String,
    val destinationDevice: SyncDevice,
    val sourceDevice: SyncDevice,
    val type: SyncType,
    val timestamp: Long,
) {

    /**
     * `targetDevice` the destination device for [SyncType.SOURCE], or the source device
     * for any other synchronization type
     */
    val targetDevice = when (type) {
        SOURCE -> destinationDevice

        else -> sourceDevice
    }

}