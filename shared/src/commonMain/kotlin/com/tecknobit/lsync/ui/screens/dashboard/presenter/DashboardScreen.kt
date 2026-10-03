@file:OptIn(ExperimentalComposeApi::class)

package com.tecknobit.lsync.ui.screens.dashboard.presenter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.ui.Modifier
import com.tecknobit.equinoxcompose.components.ColumnContainer
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.lsync.ui.components.LSyncScaffold
import com.tecknobit.lsync.ui.screens.dashboard.components.SyncTargetsArea
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel
import com.tecknobit.lsync.ui.screens.dashboard.providers.DashboardScreenProvider
import io.github.vinceglb.filekit.PlatformFile
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.new_sync

class DashboardScreen : EquinoxScreen<DashboardScreenViewModel>(
    viewModel = DashboardScreenViewModel()
) {

    @Composable
    override fun ArrangeScreenContent() {
        DashboardScreenProvider(
            viewModel = viewModel
        ) {
            LSyncScaffold(
                title = Res.string.new_sync
            ) { paddingValues ->
                ColumnContainer(
                    innerModifier = Modifier
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    SyncTargetsArea(
                        paddingValues = paddingValues,
                        onFromTargetSelected = { fromTarget: PlatformFile ->
                            viewModel.fromTargetSelected(
                                fromTarget = fromTarget
                            )
                        },
                        onToTargetSelected = { toTarget ->
                            viewModel.toTargetSelected(
                                toTarget = toTarget
                            )
                        },
                        onSync = { fromTarget, toTarget ->
                            viewModel.startSync(
                                fromTarget = fromTarget,
                                toTarget = toTarget
                            )
                        },
                    )
                }
            }
        }
    }

    @Composable
    override fun CollectStates() {
    }

}