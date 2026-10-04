package com.tecknobit.lsync.ui.screens.dashboard.states

enum class SyncingStatus {

    PENDING,

    SUCCESS,

    FAILED

}

data class SyncingState(
    var totalFiles: Long = 0,
    var sizeAmount: Long = 0,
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

    val syncingProgress = (syncedFiles * COMPLETED_SYNCING) / totalFiles

    val isSyncingCompleted = syncingProgress == COMPLETED_SYNCING

    val syncDurationMillis = endTimestamp - startTimestamp
}
