package com.tecknobit.lsync.ui.screens.dashboard.states

data class DashboardUiState(
    var totalFiles: Long = 0,
    var sizeAmount: Long = 0,
    var estimatedTime: Long = 0,
    var syncedFiles: Long = 0,
    var syncingProgress: Float = 0f,
    var addedFiles: Long = 0,
    var removedFiles: Long = 0,
    val isSyncing: Boolean = false,
) {

    val isSyncingCompleted = syncedFiles == totalFiles

}
