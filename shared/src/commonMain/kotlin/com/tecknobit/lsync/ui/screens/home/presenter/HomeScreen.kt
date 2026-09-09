package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel

class HomeScreen : EquinoxScreen<HomeScreenViewModel>(
    viewModel = HomeScreenViewModel()
) {

    @Composable
    override fun ArrangeScreenContent() {

    }

    @Composable
    override fun CollectStates() {
    }

}