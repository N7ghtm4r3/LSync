package com.tecknobit.lsync.ui.screens.dashboard.presenter

import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.lsync.ui.components.LSyncScaffold
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.open

class DashboardScreen : EquinoxScreen<DashboardScreenViewModel>(
    viewModel = DashboardScreenViewModel()
) {

    @Composable
    override fun ArrangeScreenContent() {
        LSyncScaffold(
            title = Res.string.open
        ) {

        }
    }

    @Composable
    override fun CollectStates() {
    }

}