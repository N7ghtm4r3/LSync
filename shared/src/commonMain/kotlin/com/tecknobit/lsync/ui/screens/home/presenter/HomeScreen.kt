@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.closeApplicationOnNavBack
import com.tecknobit.lsync.helpers.navToDashboardScreen
import com.tecknobit.lsync.ui.components.LSyncScaffold
import com.tecknobit.lsync.ui.screens.home.components.SyncHistory
import com.tecknobit.lsync.ui.screens.home.components.detail.LSyncDetail
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import com.tecknobit.lsync.ui.screens.home.providers.HomeScreenProvider
import kotlinx.coroutines.launch
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.syncs
import zed.rainxch.rikkaui.foundation.RikkaTheme

class HomeScreen : EquinoxScreen<HomeScreenViewModel>(
    viewModel = HomeScreenViewModel()
) {

    @Composable
    @LayoutCoordinator
    override fun ArrangeScreenContent() {
        closeApplicationOnNavBack()

        val listDetailPaneScaffoldNavigator = rememberListDetailPaneScaffoldNavigator(
            scaffoldDirective = resolveScaffoldDirective()
        )

        HomeScreenProvider(
            viewModel = viewModel,
            listDetailPaneScaffoldNavigator = listDetailPaneScaffoldNavigator
        ) {
            val scope = rememberCoroutineScope()
            val canGoBack by derivedStateOf {
                listDetailPaneScaffoldNavigator.isListPaneHidden()
            }

            LSyncScaffold(
                title = Res.string.syncs,
                canGoBack = canGoBack,
                onNavBack = {
                    scope.launch {
                        listDetailPaneScaffoldNavigator.navigateBack()
                    }
                }
            ) { paddingValues ->
                ListDetailPaneScaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = paddingValues.calculateTopPadding(),
                        ),
                    directive = listDetailPaneScaffoldNavigator.scaffoldDirective,
                    value = listDetailPaneScaffoldNavigator.scaffoldValue,
                    listPane = {
                        AnimatedPane {
                            SyncHistory(
                                modifier = Modifier
                                    .padding(
                                        top = 16.dp
                                    ),
                                historyRecords = viewModel.lSyncHistory,
                                onSearch = { searchQuery ->
                                    viewModel.refreshHistory(
                                        query = searchQuery
                                    )
                                },
                                onLSyncSelected = { sync ->
                                    val syncId = sync.id
                                    viewModel.selectSynchronization(
                                        selectedSyncId = syncId
                                    )

                                    scope.launch {
                                        listDetailPaneScaffoldNavigator.navigateTo(
                                            pane = ListDetailPaneScaffoldRole.Detail,
                                            contentKey = syncId
                                        )
                                    }
                                },
                                onTypeSelected = { type ->
                                    viewModel.refreshHistory(
                                        type = type
                                    )
                                },
                                onTimeRangeSelected = { timeRange ->
                                    viewModel.refreshHistory(
                                        timeRange = timeRange
                                    )
                                },
                                onSyncAdd = { navToDashboardScreen() }
                            )
                        }
                    },
                    detailPane = {
                        AnimatedPane(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    color = resolveSecondPanelBackground()
                                )
                        ) {
                            val syncId by viewModel.selectedSyncId.collectAsStateWithLifecycle()

                            LSyncDetail(
                                lSyncId = syncId
                            )
                        }
                    }
                )
            }
        }
    }

    @Composable
    private fun resolveScaffoldDirective(): PaneScaffoldDirective {
        val scaffoldDirective = calculatePaneScaffoldDirective(
            windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
        )

        return scaffoldDirective.copy(
            maxHorizontalPartitions = responsiveAssignment(
                onExpandedSizeClass = { 2 },
                onMediumSizeClass = { 1 },
                onCompactSizeClass = { 1 }
            )
        )
    }

    private fun ThreePaneScaffoldNavigator<Any>.isListPaneHidden(): Boolean {
        val listPane = scaffoldValue[ListDetailPaneScaffoldRole.List]

        return listPane != PaneAdaptedValue.Expanded
    }

    @Composable
    private fun resolveSecondPanelBackground(): Color {
        val colors = RikkaTheme.colors

        return responsiveAssignment(
            onExpandedSizeClass = { colors.surface },
            onMediumSizeClass = { colors.surface },
            onCompactSizeClass = { colors.background }
        )
    }

    @Composable
    override fun CollectStates() {
    }

}