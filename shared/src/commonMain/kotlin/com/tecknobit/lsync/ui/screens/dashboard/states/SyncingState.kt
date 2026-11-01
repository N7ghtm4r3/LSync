package com.tecknobit.lsync.ui.screens.dashboard.states

import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.PENDING
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.SUCCESS
import io.github.vinceglb.filekit.PlatformFile

enum class SyncingStatus {

    PENDING,

    SUCCESS,

    FAILED

}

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

    val syncingProgress = if(totalFilesCount == 0L)
        0f
    else
        (syncedFiles * 1f) / totalFilesCount

    val isSyncingCompleted
        get() = status != PENDING

    val syncDurationMillis = endTimestamp - startTimestamp

}
