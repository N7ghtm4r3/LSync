package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import org.jetbrains.compose.resources.DrawableResource
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardVariant

@Composable
fun SyncTargetSelector(
    modifier: Modifier = Modifier,
    title: String,
    unselectedTargetResource: DrawableResource,
    unselectedTargetResourceSize: Dp = responsiveAssignment(
        onExpandedSizeClass = { 275.dp },
        onMediumSizeClass = { 225.dp },
        onCompactSizeClass = { 200.dp }
    )
) {
    var target by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = modifier,
        variant = CardVariant.Elevated,
        animation = CardAnimation.Hover,
        onClick = {

        }
    ) {
        AnimatedContent(
            targetState = target.isBlank()
        ) { isUnselectedTarget ->
            if (isUnselectedTarget) {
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