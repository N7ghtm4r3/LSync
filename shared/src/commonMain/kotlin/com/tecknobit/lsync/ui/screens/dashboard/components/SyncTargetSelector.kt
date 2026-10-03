package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher
import io.github.vinceglb.filekit.path
import org.jetbrains.compose.resources.DrawableResource
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text

@Composable
fun SyncTargetSelector(
    modifier: Modifier = Modifier,
    title: String,
    initialSelectedTarget: PlatformFile? = null,
    unselectedTargetResource: DrawableResource,
    unselectedTargetResourceSize: Dp = responsiveAssignment(
        onExpandedSizeClass = { 275.dp },
        onMediumSizeClass = { 225.dp },
        onCompactSizeClass = { 200.dp }
    ),
    onTargetSelected: (PlatformFile) -> Unit
) {
    var target by retain { mutableStateOf(initialSelectedTarget) }
    val launcher = rememberDirectoryPickerLauncher(
        onResult = { directory ->
            directory?.let {
                target = directory

                onTargetSelected(it)
            }
        },
    )

    Card(
        modifier = modifier,
        variant = CardVariant.Elevated,
        animation = CardAnimation.Hover,
        onClick = { launcher.launch() }
    ) {
        AnimatedContent(
            targetState = target != null
        ) { isTargetSelected ->
            if (isTargetSelected) {
                SelectedTarget(
                    target = target!!
                )
            } else {
                UnselectedTarget(
                    title = title,
                    resource = unselectedTargetResource,
                    size = unselectedTargetResourceSize
                )
            }
        }
    }
}

@Composable
private fun UnselectedTarget(
    title: String,
    resource: DrawableResource,
    size: Dp
) {
    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        resourceSize = size,
        verticalSpacing = 16.dp,
        resource = resource,
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title
    )
}

@Composable
private fun SelectedTarget(
    target: PlatformFile
) {
    Text(
        text = target.path
    )
}