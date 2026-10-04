package com.tecknobit.lsync.ui.screens.dashboard.states

import com.tecknobit.lsync.helpers.SyncManager
import io.github.vinceglb.filekit.PlatformFile

enum class SyncingStatus {

    PENDING,

    SUCCESS,

    FAILED

}

data class SyncingState(
    var totalFiles: List<PlatformFile> = emptyList(),
    var estimatedTime: Long = 0,
    var syncedFiles: Long = 0,
    var addedFiles: Long = 0,
    var removedFiles: Long = 0,
    val isSyncing: Boolean = false,
    var status: SyncingStatus = SyncingStatus.PENDING,
    var overwrittenFiles: Long = 0,
    var startTimestamp: Long = 0,
    var endTimestamp: Long = 0,
) {

    private companion object {

        const val COMPLETED_SYNCING = 100f

    }

    val totalFilesCount = totalFiles.size.toLong()

    val sizeAmount = SyncManager.resolveTotalSize(
        files = totalFiles
    )

    val syncingProgress = (syncedFiles * COMPLETED_SYNCING) / totalFilesCount

    val isSyncingCompleted = syncingProgress == COMPLETED_SYNCING

    val syncDurationMillis = endTimestamp - startTimestamp
}
