@file:OptIn(ExperimentalComposeApi::class)

package com.tecknobit.lsync.ui.screens.dashboard.presenter

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecknobit.equinoxcompose.components.ColumnContainer
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.lsync.ui.components.LSyncScaffold
import com.tecknobit.lsync.ui.screens.dashboard.components.SyncStatus
import com.tecknobit.lsync.ui.screens.dashboard.components.SyncTargetsArea
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel
import com.tecknobit.lsync.ui.screens.dashboard.providers.DashboardScreenProvider
import io.github.vinceglb.filekit.PlatformFile
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.new_sync

/**
 * The [DashboardScreen] displays folder selectors, synchronization progress, and the resulting status
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @see EquinoxScreen
 */
class DashboardScreen : EquinoxScreen<DashboardScreenViewModel>(
    viewModel = DashboardScreenViewModel()
) {

    /**
     * The dashboard content used to select synchronization folders and display progress or completion status
     */
    @Composable
    override fun ArrangeScreenContent() {
        val syncingState by viewModel.syncingState.collectAsStateWithLifecycle()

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
                    AnimatedContent(
                        targetState = syncingState.isSyncingCompleted
                    ) { isSyncingCompleted ->
                        if (isSyncingCompleted) {
                            SyncStatus(
                                modifier = Modifier
                                    .padding(
                                        top = paddingValues.calculateTopPadding()
                                    ),
                                viewModel = viewModel,
                                status = syncingState.status
                            )
                        } else {
                            SyncTargetsArea(
                                paddingValues = paddingValues,
                                initialSourceTarget = viewModel.sourceTarget,
                                initialDestinationTarget = viewModel.destinationTarget,
                                onSourceTargetSelected = { sourceTarget: PlatformFile ->
                                    viewModel.sourceTargetSelected(
                                        sourceTarget = sourceTarget
                                    )
                                },
                                onDestinationTargetSelected = { destinationTarget ->
                                    viewModel.destinationTargetSelected(
                                        destinationTarget = destinationTarget
                                    )
                                },
                                onSync = { sourceTarget, destinationTarget ->
                                    viewModel.startSync(
                                        sourceTarget = sourceTarget,
                                        destinationTarget = destinationTarget
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Method used to provide the screen state-collection hook
     */
    @Composable
    override fun CollectStates() {
    }

}