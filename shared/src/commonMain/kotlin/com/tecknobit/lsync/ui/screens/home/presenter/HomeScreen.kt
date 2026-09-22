package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.lsync.ui.screens.home.components.CompactSyncPage
import com.tecknobit.lsync.ui.screens.home.components.ExpandedSyncPage
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel

class HomeScreen : EquinoxScreen<HomeScreenViewModel>(
    viewModel = HomeScreenViewModel()
) {

    @Composable
    @LayoutCoordinator
    override fun ArrangeScreenContent() {
        ResponsiveContent(
            onExpandedSizeClass = {
                ExpandedSyncPage(
                    viewModel = viewModel
                )
            },
            onMediumSizeClass = {
                ExpandedSyncPage(
                    viewModel = viewModel
                )
            },
            onCompactSizeClass = {
                CompactSyncPage(
                    viewModel = viewModel
                )
            }
        )
    }

    @Composable
    override fun CollectStates() {
    }

}