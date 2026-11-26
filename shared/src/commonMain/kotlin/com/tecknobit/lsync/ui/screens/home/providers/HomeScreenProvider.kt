@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.providers

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel

// TODO: TO ANNOTATE WITH ANNOTATION
/**
 * The `HomeScreenContext` class is useful to share the home screen dependencies with descendant components
 *
 * @property viewModel The support viewmodel shared by the screen content
 * @property listDetailPaneScaffoldNavigator The navigator managing the history and detail panes
 *
 * @author N7ghtm4r3 - Tecknobit
 */
data class HomeScreenContext(
    val viewModel: HomeScreenViewModel,
    val listDetailPaneScaffoldNavigator: ThreePaneScaffoldNavigator<Any>
)

// TODO: TO ANNOTATE WITH ANNOTATION
/**
 * `LocalHomeScreen` the screen context supplied by [HomeScreenProvider]
 */
val LocalHomeScreen = compositionLocalOf<HomeScreenContext> {
    error("HomeScreenProvider is required")
}

// TODO: TO ANNOTATE WITH ANNOTATION
/**
 * Component used to provide the home screen dependencies to descendant content
 *
 * @param viewModel The support viewmodel to provide to the content
 * @param listDetailPaneScaffoldNavigator The navigator to provide for history and detail pane navigation
 * @param content The content receiving the screen context
 */
@Composable
fun HomeScreenProvider(
    viewModel: HomeScreenViewModel,
    listDetailPaneScaffoldNavigator: ThreePaneScaffoldNavigator<Any>,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        value = LocalHomeScreen provides HomeScreenContext(
            viewModel = viewModel,
            listDetailPaneScaffoldNavigator = listDetailPaneScaffoldNavigator
        ),
        content = content
    )
}

