package com.tecknobit.lsync.ui.screens.dashboard.states

import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.PENDING
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.SUCCESS
import io.github.vinceglb.filekit.PlatformFile

/**
 * The `SyncingStatus` enum is useful to represent the outcome of synchronization processing
 *
 * @author N7ghtm4r3 - Tecknobit
 */
enum class SyncingStatus {

    /**
     * `PENDING` the state before a synchronization outcome is recorded
     */
    PENDING,

    /**
     * `SUCCESS` the state marking successful synchronization processing
     */
    SUCCESS,

    /**
     * `FAILED` the state marking a caught synchronization failure
     */
    FAILED

}

/**
 * The `SyncingState` class is useful to represent a snapshot of folder analysis and synchronization progress
 *
 * @property destinationFolder The destination folder associated with the state, or `null` when absent
 * @property sizeAmount The total source file size in bytes
 * @property totalFilesCount The number of files found in the source folder
 * @property estimatedTime The estimated remaining duration in seconds, or `-1` before an estimate is
 *     available
 * @property syncedFiles The number of source files processed, including skipped files
 * @property addedFiles The number of files added to the destination
 * @property removedFiles The number of stale files removed from the destination
 * @property ignoredFiles The number of files skipped during processing
 * @property isLoadingSyncingContent Whether the source folder contents are being analyzed
 * @property isSyncing Whether synchronization processing is active
 * @property status The synchronization processing outcome
 * @property overwrittenFiles The number of destination files overwritten
 * @property startTimestamp The start timestamp in milliseconds since the Unix epoch
 * @property endTimestamp The end timestamp in milliseconds since the Unix epoch
 *
 * @author N7ghtm4r3 - Tecknobit
 */
data class SyncingState(
    var destinationFolder: PlatformFile? = null,
    val sizeAmount: Long = 0L,
    var totalFilesCount: Long = 0,
    var estimatedTime: Long = -1,
    var syncedFiles: Long = 0,
    var addedFiles: Long = 0,
    var removedFiles: Long = 0,
    var ignoredFiles: Long = 0,
    val isLoadingSyncingContent: Boolean = false,
    val isSyncing: Boolean = false,
    var status: SyncingStatus = PENDING,
    var overwrittenFiles: Long = 0,
    var startTimestamp: Long = 0,
    var endTimestamp: Long = 0,
) {

    /**
     * `syncingProgress` the ratio of processed files to total source files at state construction, or zero
     * when the source contains no files
     */
    val syncingProgress = if(totalFilesCount == 0L)
        0f
    else
        (syncedFiles * 1f) / totalFilesCount

    /**
     * `isSyncingCompleted` whether the current status records a synchronization outcome
     */
    val isSyncingCompleted
        get() = status != PENDING

    /**
     * `syncDurationMillis` the difference between end and start timestamps in milliseconds at state
     * construction
     */
    val syncDurationMillis = endTimestamp - startTimestamp

}
