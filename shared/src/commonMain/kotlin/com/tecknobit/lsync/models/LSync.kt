package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import kotlinx.serialization.Serializable

/**
 * The `LSync` class is useful to represent a synchronization with its devices,
 * statistics, and file changes
 *
 * @property id The identifier of the synchronization record
 * @property destinationDevice The device and folder receiving the synchronized files
 * @property sourceDevice The device and folder providing the files to synchronize
 * @property type The synchronization role represented by the record
 * @property stats The duration, source size, and skipped-file count of the synchronization
 * @property diff The counts of files added, removed, or overwritten in the destination
 * @property timestamp The timestamp of the synchronization record in milliseconds since the Unix epoch
 *
 * @author N7ghtm4r3 - Tecknobit
 */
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

    /**
     * Constructor to init the [LSync] class before assigning its record metadata
     *
     * The identifier is empty and the timestamp is zero. Saving through
     * [com.tecknobit.lsync.repositories.LSyncRepository.saveSync] generates a new
     * identifier and timestamp for the stored record
     *
     * @param destinationDevice The device and folder receiving the synchronized files
     * @param sourceDevice The device and folder providing the files to synchronize
     * @param type The synchronization role represented by the record
     * @param stats The statistics collected during the synchronization
     * @param diff The file changes recorded in the destination
     */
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

    /**
     * The `SyncDevice` class is useful to represent a device and its synchronization folder
     *
     * @property deviceId The identifier associated with the device in the record
     * @property deviceName The name of the device
     * @property folder The path of the folder used by the device for the synchronization
     * @property type The platform category of the device
     *
     * @author N7ghtm4r3 - Tecknobit
     */
    @Serializable
    data class SyncDevice(
        val deviceId: String,
        val deviceName: String,
        val folder: String,
        val type: DeviceType,
    )

    /**
     * The `SyncStats` class is useful to represent the statistics of a synchronization
     *
     * @property duration The duration of the synchronization in milliseconds
     * @property size The total size of the source files in bytes
     * @property ignoredFiles The number of files skipped during the synchronization
     *
     * @author N7ghtm4r3 - Tecknobit
     */
    @Serializable
    data class SyncStats(
        val duration: Long,
        val size: Long,
        val ignoredFiles: Long
    )

    /**
     * The `SyncDiff` class is useful to represent the file changes in the destination folder
     *
     * @property addedFiles The number of files added to the destination
     * @property removedFiles The number of stale files removed from the destination
     * @property overwrittenFile The number of existing destination files overwritten
     *
     * @author N7ghtm4r3 - Tecknobit
     */
    @Serializable
    data class SyncDiff(
        val addedFiles: Long,
        val removedFiles: Long,
        val overwrittenFile: Long
    ) {

        /**
         * `totalFiles` the total number of added, removed, and overwritten files, excluding skipped files
         */
        val totalFiles = addedFiles + removedFiles + overwrittenFile

    }

}