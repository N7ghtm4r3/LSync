package com.tecknobit.lsync.ui.screens.dashboard.presentation

import androidx.compose.material3.SnackbarHostState
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.lsync.ui.screens.dashboard.states.DashboardUiState
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class DashboardScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    private val _dashboardUiState = MutableStateFlow(
        value = DashboardUiState()
    )
    val dashboardUiState = _dashboardUiState.asStateFlow()

    fun fromTargetSelected(
        fromTarget: PlatformFile,
    ) {
        _dashboardUiState.update {
            it.copy(
                totalFiles = Random.nextLong(1000000),
                sizeAmount = Random.nextLong(1000000),
                estimatedTime = Random.nextLong(1000000)
            )
        }
    }

    fun toTargetSelected(
        toTarget: PlatformFile,
    ) {
        /* no-op */
    }

    fun startSync(
        fromTarget: PlatformFile,
        toTarget: PlatformFile,
    ) {
        _dashboardUiState.update {
            it.copy(
                syncedFiles = Random.nextLong(1000000),
                syncingProgress = Random.nextFloat(),
                addedFiles = Random.nextLong(1000000),
                removedFiles = Random.nextLong(1000000),
                isSyncing = true
            )
        }
    }

}