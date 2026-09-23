@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.lsync.ui.screens.home.components.LSyncDetail
import com.tecknobit.lsync.ui.screens.home.components.PreviousLSyncList
import com.tecknobit.lsync.ui.screens.home.data.LSync
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import kotlinx.coroutines.launch

class HomeScreen : EquinoxScreen<HomeScreenViewModel>(
    viewModel = HomeScreenViewModel()
) {

    @Composable
    @LayoutCoordinator
    override fun ArrangeScreenContent() {
        val listDetailPaneScaffoldNavigator = rememberListDetailPaneScaffoldNavigator()
        var selectedLSync by retain { mutableStateOf<LSync?>(null) }

        ListDetailPaneScaffold(
            modifier = Modifier
                .fillMaxSize(),
            directive = listDetailPaneScaffoldNavigator.scaffoldDirective,
            value = listDetailPaneScaffoldNavigator.scaffoldValue,
            listPane = {
                val scope = rememberCoroutineScope()
                val previousLSync by viewModel.previousLSync.collectAsStateWithLifecycle()

                AnimatedPane {
                    PreviousLSyncList(
                        previousLSync = previousLSync,
                        onLSyncSelected = {
                            selectedLSync = it

                            scope.launch {
                                listDetailPaneScaffoldNavigator.navigateTo(
                                    pane = ThreePaneScaffoldRole.Secondary
                                )
                            }
                        }
                    )
                }
            },
            detailPane = {
                AnimatedPane {
                    LSyncDetail(
                        lSync = selectedLSync
                    )
                }
            }
        )
    }

    override fun onStart() {
        super.onStart()

        viewModel.retrievePreviousLSync()
    }

    @Composable
    override fun CollectStates() {
    }

}