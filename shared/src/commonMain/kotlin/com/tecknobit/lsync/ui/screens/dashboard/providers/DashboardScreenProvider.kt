@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.dashboard.providers

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel

// TODO: TO ANNOTATE WITH ANNOTATION
/**
 * The `DashboardScreenContext` class is useful to share the dashboard screen dependencies with descendant
 * components
 *
 * @property viewModel The support viewmodel shared by the screen content
 *
 * @author N7ghtm4r3 - Tecknobit
 */
data class DashboardScreenContext(
    val viewModel: DashboardScreenViewModel,
)

// TODO: TO ANNOTATE WITH ANNOTATION
/**
 * `LocalDashboardScreen` the screen context supplied by [DashboardScreenProvider]
 */
val LocalDashboardScreen = compositionLocalOf<DashboardScreenContext> {
    error("HomeScreenProvider is required")
}

// TODO: TO ANNOTATE WITH ANNOTATION
/**
 * Component used to provide the dashboard screen dependencies to descendant content
 *
 * @param viewModel The support viewmodel to provide to the content
 * @param content The content receiving the screen context
 */
@Composable
fun DashboardScreenProvider(
    viewModel: DashboardScreenViewModel,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        value = LocalDashboardScreen provides DashboardScreenContext(
            viewModel = viewModel
        ),
        content = content
    )
}

