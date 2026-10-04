package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.annotations.EmptyStateComponent
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.equinoxcore.annotations.Implementation
import com.tecknobit.lsync.helpers.navBack
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.FAILED
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.SUCCESS
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import com.tecknobit.lsync.ui.theme.isDarkTheme
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.`continue`
import lsync.shared.generated.resources.retry
import lsync.shared.generated.resources.syncing_completed_successfully
import lsync.shared.generated.resources.syncing_failed
import lsync.shared.generated.resources.undraw_certification
import lsync.shared.generated.resources.undraw_certification_dark
import lsync.shared.generated.resources.undraw_notify
import lsync.shared.generated.resources.undraw_notify_dark
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.button.ButtonVariant
import zed.rainxch.rikkaui.components.ui.text.Text

@Composable
fun SyncStatus(
    modifier: Modifier = Modifier,
    viewModel: DashboardScreenViewModel,
    status: SyncingStatus,
) {
    val modifier = modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())

    when (status) {
        SUCCESS -> {
            SyncCompletedSuccessfully(
                modifier = modifier
            )
        }

        FAILED -> {
            SyncFailed(
                modifier = modifier,
                viewModel = viewModel
            )
        }

        else -> {}
    }
}

@Composable
@EmptyStateComponent
private fun SyncCompletedSuccessfully(
    modifier: Modifier = Modifier,
) {
    SyncStatusImpl(
        modifier = modifier,
        lightResource = Res.drawable.undraw_certification,
        darkResource = Res.drawable.undraw_certification_dark,
        titleRes = Res.string.syncing_completed_successfully,
        action = {
            Button(
                onClick = { navBack() }
            ) {
                Text(
                    text = stringResource(Res.string.`continue`)
                )
            }
        }
    )
}

@Composable
@EmptyStateComponent
private fun SyncFailed(
    modifier: Modifier = Modifier,
    viewModel: DashboardScreenViewModel,
) {
    SyncStatusImpl(
        modifier = modifier,
        size = responsiveAssignment(
            onExpandedSizeClass = { 325.dp },
            onMediumSizeClass = { 275.dp },
            onCompactSizeClass = { 250.dp }
        ),
        lightResource = Res.drawable.undraw_notify,
        darkResource = Res.drawable.undraw_notify_dark,
        titleRes = Res.string.syncing_failed,
        action = {
            Button(
                variant = ButtonVariant.Destructive,
                onClick = {
                    viewModel.retry()
                }
            ) {
                Text(
                    text = stringResource(Res.string.retry)
                )
            }
        }
    )
}

@Composable
@Implementation
@EmptyStateComponent
private fun SyncStatusImpl(
    modifier: Modifier = Modifier,
    size: Dp = responsiveAssignment(
        onExpandedSizeClass = { 275.dp },
        onMediumSizeClass = { 225.dp },
        onCompactSizeClass = { 200.dp }
    ),
    lightResource: DrawableResource,
    darkResource: DrawableResource,
    titleRes: StringResource,
    action: @Composable () -> Unit,
) {
    val title = stringResource(titleRes)

    EmptyState(
        containerModifier = modifier,
        resourceSize = size,
        verticalSpacing = 16.dp,
        lightResource = lightResource,
        darkResource = darkResource,
        useDarkResource = isDarkTheme(),
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title,
        action = action
    )
}
