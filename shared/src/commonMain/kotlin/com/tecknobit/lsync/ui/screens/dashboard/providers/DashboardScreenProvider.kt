@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.dashboard.providers

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel

// TODO: TO ANNOTATE WITH ANNOTATION
data class DashboardScreenContext(
    val viewModel: DashboardScreenViewModel,
)

// TODO: TO ANNOTATE WITH ANNOTATION
val LocalDashboardScreen = compositionLocalOf<DashboardScreenContext> {
    error("HomeScreenProvider is required")
}

// TODO: TO ANNOTATE WITH ANNOTATION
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

