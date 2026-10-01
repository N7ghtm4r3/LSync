@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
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
import com.tecknobit.lsync.ui.screens.home.components.HistoricLSync
import com.tecknobit.lsync.ui.screens.home.components.detail.LSyncDetail
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import com.tecknobit.lsync.ui.screens.home.providers.HomeScreenProvider
import com.tecknobit.lsync.ui.theme.icons.MaterialIconsArrowBackIos
import kotlinx.coroutines.launch
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.nav_back
import lsync.shared.generated.resources.syncs
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

class HomeScreen : EquinoxScreen<HomeScreenViewModel>(
    viewModel = HomeScreenViewModel()
) {

    @Composable
    @LayoutCoordinator
    override fun ArrangeScreenContent() {
        closeApplicationOnNavBack()

        val scaffoldDirective = resolveScaffoldDirective()
        val listDetailPaneScaffoldNavigator = rememberListDetailPaneScaffoldNavigator(
            scaffoldDirective = scaffoldDirective
        )

        HomeScreenProvider(
            viewModel = viewModel,
            listDetailPaneScaffoldNavigator = listDetailPaneScaffoldNavigator
        ) {
            val scope = rememberCoroutineScope()

            Scaffold(
                containerColor = RikkaTheme.colors.background,
                topBar = {
                    MediumTopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = RikkaTheme.colors.primary
                        ),
                        navigationIcon = {
                            AnimatedVisibility(
                                visible = listDetailPaneScaffoldNavigator.isListPaneHidden()
                            ) {
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            listDetailPaneScaffoldNavigator.navigateBack()
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = MaterialIconsArrowBackIos,
                                        contentDescription = stringResource(Res.string.nav_back),
                                        tint = RikkaTheme.colors.onPrimary
                                    )
                                }
                            }
                        },
                        title = {
                            Text(
                                text = stringResource(Res.string.syncs),
                                variant = TextVariant.H2,
                                color = RikkaTheme.colors.onPrimary
                            )
                        }
                    )
                },
                floatingActionButton = {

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
                            HistoricLSync(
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
                                }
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