@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.providers

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel

// TODO: TO ANNOTATE WITH ANNOTATION
data class HomeScreenContext(
    val viewModel: HomeScreenViewModel,
    val listDetailPaneScaffoldNavigator: ThreePaneScaffoldNavigator<Any>
)

// TODO: TO ANNOTATE WITH ANNOTATION
val LocalHomeScreen = compositionLocalOf<HomeScreenContext> {
    error("HomeScreenProvider is required")
}

// TODO: TO ANNOTATE WITH ANNOTATION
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

