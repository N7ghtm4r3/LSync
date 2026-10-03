package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.COMPACT_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.COMPACT_EXPANDED_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.EXPANDED_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.MEDIUM_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClassComponent
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.lsync.ui.theme.icons.FluentuiSystemIconsArrowSync
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.select_targets_for_the_sync
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.fab.Fab
import zed.rainxch.rikkaui.components.ui.fab.FabSize

@Composable
@LayoutCoordinator
fun SyncTargetsArea(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues
) {
    ResponsiveContent(
        onExpandedSizeClass = {
            HorizontalSyncTargetsArea(
                modifier = modifier
            )
        },
        onMediumSizeClass = {
            VerticalSyncTargetsArea(
                modifier = modifier,
                paddingValues = paddingValues
            )
        },
        onExpandedWidthCompactHeight = {
            HorizontalSyncTargetsArea(
                modifier = modifier
            )
        },
        onCompactSizeClass = {
            VerticalSyncTargetsArea(
                modifier = modifier,
                paddingValues = paddingValues
            )
        }
    )
}

@Composable
@ResponsiveClassComponent(classes = [EXPANDED_CONTENT, COMPACT_EXPANDED_CONTENT])
private fun HorizontalSyncTargetsArea(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(
                horizontal = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(50.dp)
    ) {
        SyncTargetSelector(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(0.4f)
        )

        SyncIndicator(
            size = FabSize.Large,
        )

        SyncTargetSelector(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(0.4f)
        )
    }
}

@Composable
@ResponsiveClassComponent(classes = [MEDIUM_CONTENT, COMPACT_CONTENT])
private fun VerticalSyncTargetsArea(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues
) {
    Column(
        modifier = modifier
            .padding(
                top = paddingValues.calculateTopPadding() + 16.dp,
                bottom = 16.dp
            )
            .padding(
                horizontal = 16.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        SyncTargetSelector(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .heightIn(
                    max = 200.dp
                )
        )

        SyncIndicator()

        SyncTargetSelector(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .heightIn(
                    max = 200.dp
                )
        )
    }
}

@Composable
private fun SyncIndicator(
    size: FabSize = FabSize.Default
) {
    Fab(
        label = stringResource(Res.string.select_targets_for_the_sync),
        size = size,
        icon = FluentuiSystemIconsArrowSync,
        onClick = {

        }
    )
}