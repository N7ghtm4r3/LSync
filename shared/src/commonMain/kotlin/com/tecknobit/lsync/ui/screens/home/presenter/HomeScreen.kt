@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.equinoxcore.annotations.Attachment
import com.tecknobit.lsync.ui.screens.home.components.LSyncDetail
import com.tecknobit.lsync.ui.screens.home.components.PreviousLSyncList
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnTextStyle
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme
import kotlinx.coroutines.launch
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

class HomeScreen : EquinoxScreen<HomeScreenViewModel>(
    viewModel = HomeScreenViewModel()
) {

    @Composable
    @LayoutCoordinator
    override fun ArrangeScreenContent() {
        val scaffoldDirective = resolveScaffoldDirective()
        val listDetailPaneScaffoldNavigator = rememberListDetailPaneScaffoldNavigator(
            scaffoldDirective = scaffoldDirective
        )
        val scope = rememberCoroutineScope()

        Scaffold(
            topBar = {
                MediumTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ShadcnTheme.current.colors.primary
                    ),
                    title = {
                        ShadcnText(
                            text = stringResource(Res.string.app_name),
                            style = ShadcnTextStyle.DisplayMedium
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
                        PreviousLSyncList(
                            previousLSync = viewModel.previousLSync,
                            contentPadding = PaddingValues(
                                top = 16.dp,
                                start = 16.dp,
                                bottom = 16.dp,
                                end = responsiveAssignment(
                                    onExpandedSizeClass = { 0.dp },
                                    onMediumSizeClass = { 0.dp },
                                    onCompactSizeClass = { 16.dp }
                                )
                            ),
                            onLSyncSelected = {
                                scope.launch {
                                    listDetailPaneScaffoldNavigator.navigateTo(
                                        pane = ListDetailPaneScaffoldRole.Detail,
                                        contentKey = it.id
                                    )
                                }
                            }
                        )
                    }
                },
                detailPane = {
                    AnimatedPane (
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ShadcnTheme.current.colors.muted)
                    ) {
                        val selectedSyncId: String? = listDetailPaneScaffoldNavigator
                            .currentDestination?.contentKey as String?

                        LSyncDetail(
                            lSyncId = selectedSyncId,
                            onBack = {
                                scope.launch {
                                    listDetailPaneScaffoldNavigator.navigateBack()
                                }
                            }
                        )
                    }
                }
            )
        }
    }

    @Attachment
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

    @Composable
    override fun CollectStates() {
    }

}