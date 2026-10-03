package com.tecknobit.lsync.ui.screens.dashboard.states

data class DashboardUiState(
    val totalFiles: Long,
    val sizeAmount: Long,
    val estimatedTime: Long,
    var syncedFile: Long,
    var syncingProgress: Long,
    val addedFiles: Long,
    val removedFiles: Long,
)
