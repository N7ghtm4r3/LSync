package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.COMPACT_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.COMPACT_EXPANDED_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.EXPANDED_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.MEDIUM_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClassComponent
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.ui.screens.dashboard.providers.LocalDashboardScreen
import com.tecknobit.lsync.ui.theme.icons.FluentuiSystemIconsArrowSync
import io.github.vinceglb.filekit.PlatformFile
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.from
import lsync.shared.generated.resources.select_targets_for_the_sync
import lsync.shared.generated.resources.to
import lsync.shared.generated.resources.undraw_download
import lsync.shared.generated.resources.undraw_download_dark
import lsync.shared.generated.resources.undraw_upload
import lsync.shared.generated.resources.undraw_upload_dark
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.fab.Fab
import zed.rainxch.rikkaui.components.ui.fab.FabSize

/**
 * Section used to arrange source and destination selectors with an availability-aware synchronization action
 *
 * The layout is horizontal on expanded or medium-width compact-height windows and vertical otherwise.
 * Synchronization state is supplied through [LocalDashboardScreen]
 *
 * @param modifier The modifier to apply to the component
 * @param paddingValues The scaffold padding used to position the selectors
 * @param initialSourceTarget The source folder used to initialize the retained selection
 * @param initialDestinationTarget The destination folder used to initialize the retained selection
 * @param onSourceTargetSelected The callback invoked after the source folder selection changes
 * @param onDestinationTargetSelected The callback invoked after the destination folder selection changes
 * @param onSync The callback invoked with the source and destination folders when synchronization is
 *     requested
 */
@Composable
@LayoutCoordinator
fun SyncTargetsArea(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues,
    initialSourceTarget: PlatformFile? = null,
    initialDestinationTarget: PlatformFile? = null,
    onSourceTargetSelected: (PlatformFile) -> Unit,
    onDestinationTargetSelected: (PlatformFile) -> Unit,
    onSync: (PlatformFile, PlatformFile) -> Unit,
) {
    val sourceTarget = retain { mutableStateOf(initialSourceTarget) }
    val destinationTarget = retain { mutableStateOf(initialDestinationTarget) }
    val syncAvailable = canBeSync(
        sourceTarget = sourceTarget,
        destinationTarget = destinationTarget
    )

    ResponsiveContent(
        onExpandedSizeClass = {
            HorizontalSyncTargetsArea(
                modifier = modifier,
                paddingValues = paddingValues,
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget,
                syncAvailable = syncAvailable,
                onSourceTargetSelected = onSourceTargetSelected,
                onDestinationTargetSelected = onDestinationTargetSelected,
                onSync = onSync
            )
        },
        onMediumSizeClass = {
            VerticalSyncTargetsArea(
                modifier = modifier,
                paddingValues = paddingValues,
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget,
                syncAvailable = syncAvailable,
                onSourceTargetSelected = onSourceTargetSelected,
                onDestinationTargetSelected = onDestinationTargetSelected,
                onSync = onSync
            )
        },
        onMediumWidthCompactHeight = {
            HorizontalSyncTargetsArea(
                modifier = modifier,
                paddingValues = paddingValues,
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget,
                syncAvailable = syncAvailable,
                onSourceTargetSelected = onSourceTargetSelected,
                onDestinationTargetSelected = onDestinationTargetSelected,
                onSync = onSync
            )
        },
        onCompactSizeClass = {
            VerticalSyncTargetsArea(
                modifier = modifier,
                paddingValues = paddingValues,
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget,
                syncAvailable = syncAvailable,
                onSourceTargetSelected = onSourceTargetSelected,
                onDestinationTargetSelected = onDestinationTargetSelected,
                onSync = onSync
            )
        }
    )
}

/**
 * Method used to check whether synchronization can be requested for the selected folders
 *
 * The action is available when both selections are present and unequal, and the state is neither loading,
 * synchronizing, nor completed
 *
 * @param sourceTarget The source folder selection state
 * @param destinationTarget The destination folder selection state
 *
 * @return whether the synchronization action is available as [Boolean]
 */
@Composable
// TODO: TO ANNOTATE WITH DEDICATED PROVIDER ANNOTATION
private fun canBeSync(
    sourceTarget: MutableState<PlatformFile?>,
    destinationTarget: MutableState<PlatformFile?>,
): Boolean {
    val localDashboardScreen = LocalDashboardScreen.current
    val viewModel = localDashboardScreen.viewModel
    val syncingState by viewModel.syncingState.collectAsStateWithLifecycle()

    val isSyncing = syncingState.isSyncing
    val isLoading = syncingState.isLoadingSyncingContent
    val isCompleted = syncingState.isSyncingCompleted
    val areTargetsSelected = sourceTarget.value != null && destinationTarget.value != null
    val areTargetsDifferent = sourceTarget.value != destinationTarget.value

    return !isSyncing && !isLoading && !isCompleted && areTargetsSelected && areTargetsDifferent
}

/**
 * Section used to display the source selector, synchronization action, and destination selector in a
 * horizontal layout
 *
 * @param modifier The modifier to apply to the component
 * @param paddingValues The scaffold padding used to position the selectors
 * @param sourceTarget The mutable source folder selection
 * @param destinationTarget The mutable destination folder selection
 * @param syncAvailable Whether the synchronization action is enabled
 * @param onSourceTargetSelected The callback invoked after the source folder selection changes
 * @param onDestinationTargetSelected The callback invoked after the destination folder selection changes
 * @param onSync The callback invoked with the source and destination folders when synchronization is
 *     requested
 */
@Composable
@ResponsiveClassComponent(classes = [EXPANDED_CONTENT, COMPACT_EXPANDED_CONTENT])
private fun HorizontalSyncTargetsArea(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues,
    sourceTarget: MutableState<PlatformFile?>,
    destinationTarget: MutableState<PlatformFile?>,
    syncAvailable: Boolean,
    onSourceTargetSelected: (PlatformFile) -> Unit,
    onDestinationTargetSelected: (PlatformFile) -> Unit,
    onSync: (PlatformFile, PlatformFile) -> Unit,
) {
    val fractionalHeight = responsiveAssignment(
        onExpandedSizeClass = { 0.5f },
        onMediumSizeClass = { 0.8f },
        onCompactSizeClass = { 0.7f }
    )

    Row(
        modifier = modifier
            .padding(
                top = paddingValues.calculateTopPadding()
            )
            .padding(
                horizontal = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(50.dp)
    ) {
        SyncTargetSelector(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(fractionalHeight),
            syncType = SyncType.SOURCE,
            initialSelectedTarget = sourceTarget.value,
            title = stringResource(Res.string.from),
            unselectedTargetLightResource = Res.drawable.undraw_upload,
            unselectedTargetDarkResource = Res.drawable.undraw_upload_dark,
            onTargetSelected = { target ->
                sourceTarget.value = target

                onSourceTargetSelected(target)
            }
        )

        SyncIndicator(
            size = FabSize.Large,
            syncAvailable = syncAvailable,
            onSync = {
                onSync(
                    sourceTarget.value!!,
                    destinationTarget.value!!
                )
            }
        )

        SyncTargetSelector(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(fractionalHeight),
            syncType = SyncType.DESTINATION,
            initialSelectedTarget = destinationTarget.value,
            title = stringResource(Res.string.to),
            unselectedTargetLightResource = Res.drawable.undraw_download,
            unselectedTargetDarkResource = Res.drawable.undraw_download_dark,
            onTargetSelected = { target ->
                destinationTarget.value = target

                onDestinationTargetSelected(target)
            }
        )
    }
}

/**
 * Section used to display the source selector, synchronization action, and destination selector in a vertical
 * layout
 *
 * @param modifier The modifier to apply to the component
 * @param paddingValues The scaffold padding used to position the selectors
 * @param sourceTarget The mutable source folder selection
 * @param destinationTarget The mutable destination folder selection
 * @param syncAvailable Whether the synchronization action is enabled
 * @param onSourceTargetSelected The callback invoked after the source folder selection changes
 * @param onDestinationTargetSelected The callback invoked after the destination folder selection changes
 * @param onSync The callback invoked with the source and destination folders when synchronization is
 *     requested
 */
@Composable
@ResponsiveClassComponent(classes = [MEDIUM_CONTENT, COMPACT_CONTENT])
private fun VerticalSyncTargetsArea(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues,
    sourceTarget: MutableState<PlatformFile?>,
    destinationTarget: MutableState<PlatformFile?>,
    syncAvailable: Boolean,
    onSourceTargetSelected: (PlatformFile) -> Unit,
    onDestinationTargetSelected: (PlatformFile) -> Unit,
    onSync: (PlatformFile, PlatformFile) -> Unit,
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
                ),
            syncType = SyncType.SOURCE,
            initialSelectedTarget = sourceTarget.value,
            title = stringResource(Res.string.from),
            unselectedTargetLightResource = Res.drawable.undraw_upload,
            unselectedTargetDarkResource = Res.drawable.undraw_upload_dark,
            onTargetSelected = { target ->
                sourceTarget.value = target

                onSourceTargetSelected(target)
            }
        )

        SyncIndicator(
            syncAvailable = syncAvailable,
            onSync = {
                onSync(
                    sourceTarget.value!!,
                    destinationTarget.value!!
                )
            }
        )

        SyncTargetSelector(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .heightIn(
                    max = 200.dp
                ),
            syncType = SyncType.DESTINATION,
            initialSelectedTarget = destinationTarget.value,
            title = stringResource(Res.string.to),
            unselectedTargetLightResource = Res.drawable.undraw_download,
            unselectedTargetDarkResource = Res.drawable.undraw_download_dark,
            onTargetSelected = { target ->
                destinationTarget.value = target

                onDestinationTargetSelected(target)
            }
        )
    }
}

/**
 * Component used to request synchronization and rotate its icon while processing is active
 *
 * @param size The size preset applied to the synchronization action
 * @param syncAvailable Whether the action accepts synchronization requests
 * @param onSync The callback invoked when the enabled synchronization action is clicked
 */
@Composable
private fun SyncIndicator(
    size: FabSize = FabSize.Default,
    syncAvailable: Boolean,
    onSync: () -> Unit
) {
    val localDashboardScreen = LocalDashboardScreen.current
    val viewModel = localDashboardScreen.viewModel
    val syncingState by viewModel.syncingState.collectAsStateWithLifecycle()

    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
        initialValue = 0F,
        targetValue = 360F,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2000,
                easing = LinearEasing
            )
        )
    )

    Fab(
        modifier = Modifier
            .graphicsLayer {
                rotationZ = if (syncingState.isSyncing)
                    angle
                else
                    0f
            },
        label = stringResource(Res.string.select_targets_for_the_sync),
        icon = FluentuiSystemIconsArrowSync,
        enabled = syncAvailable,
        size = size,
        onClick = onSync
    )
}
