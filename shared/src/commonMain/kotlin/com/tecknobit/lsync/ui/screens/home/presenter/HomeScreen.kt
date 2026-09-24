@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.presenter

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecknobit.equinoxcompose.session.screens.EquinoxScreen
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.lsync.ui.screens.home.components.LSyncDetail
import com.tecknobit.lsync.ui.screens.home.components.PreviousLSyncList
import com.tecknobit.lsync.ui.screens.home.data.LSync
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
        val listDetailPaneScaffoldNavigator = rememberListDetailPaneScaffoldNavigator()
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
                                bottom = 16.dp,
                                start = 16.dp
                            ),
                            onLSyncSelected = {
                                scope.launch {
                                    listDetailPaneScaffoldNavigator.navigateTo(
                                        pane = ThreePaneScaffoldRole.Secondary,
                                        contentKey = it.id
                                    )
                                }
                            }
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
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

    @Composable
    override fun CollectStates() {
    }

}