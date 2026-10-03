package com.tecknobit.lsync.ui.screens.dashboard.presentation

import androidx.compose.material3.SnackbarHostState
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.lsync.ui.screens.dashboard.states.DashboardUiState
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DashboardScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    private val _dashboardUiState = MutableStateFlow(
        value = DashboardUiState()
    )
    val dashboardUiState = _dashboardUiState.asStateFlow()

    fun startSync(
        fromTarget: PlatformFile,
        toTarget: PlatformFile,
    ) {

    }

}