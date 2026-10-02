package com.tecknobit.lsync.ui.screens.dashboard.presentation

import androidx.compose.material3.SnackbarHostState
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel

class DashboardScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
)