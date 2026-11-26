@file:OptIn(ExperimentalMaterial3Api::class)

package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.LSyncInformativeIcon
import com.tecknobit.lsync.ui.screens.dashboard.providers.LocalDashboardScreen
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import com.tecknobit.lsync.ui.theme.icons.Clock
import com.tecknobit.lsync.ui.theme.icons.FileMinus
import com.tecknobit.lsync.ui.theme.icons.FileOverwrite
import com.tecknobit.lsync.ui.theme.icons.FilePlus
import com.tecknobit.lsync.ui.theme.icons.Files
import com.tecknobit.lsync.ui.theme.icons.FolderOpen
import com.tecknobit.lsync.ui.theme.icons.IconRotateClockwise2
import com.tecknobit.lsync.ui.theme.icons.Package
import com.tecknobit.lsync.ui.theme.icons.TablerProgress
import com.tecknobit.lsync.ui.theme.icons.VscodeCodiconsSyncIgnored
import com.tecknobit.lsync.ui.theme.isDarkTheme
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.PickerResultLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher
import io.github.vinceglb.filekit.name
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.added_files
import lsync.shared.generated.resources.estimated_time
import lsync.shared.generated.resources.ignored_files
import lsync.shared.generated.resources.overwritten_files
import lsync.shared.generated.resources.removed_files
import lsync.shared.generated.resources.size_amount
import lsync.shared.generated.resources.synced_files
import lsync.shared.generated.resources.syncing_progress
import lsync.shared.generated.resources.total_files
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.DrawableResource
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardColorValues
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.progress.Progress
import zed.rainxch.rikkaui.components.ui.progress.ProgressAnimation
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme
import kotlin.time.Duration.Companion.seconds

/**
 * Component used to select a synchronization folder and display the statistics associated with its role
 *
 * Directory-picker cancellation preserves the selection. The selected-folder content receives synchronization
 * state through [LocalDashboardScreen]
 *
 * @param modifier The modifier to apply to the component
 * @param syncType The source or destination role represented by the selector
 * @param title The title displayed before a folder is selected
 * @param initialSelectedTarget The folder used to initialize the retained selection, or `null` for an empty
 *     selection
 * @param unselectedTargetLightResource The illustration displayed for an empty selection in the light theme
 * @param unselectedTargetDarkResource The illustration displayed for an empty selection in the dark theme
 * @param unselectedTargetResourceSize The size applied to the empty-selection illustration
 * @param onTargetSelected The callback invoked after the picker returns a selected folder
 *
 * @throws IllegalStateException when a selected target is rendered for [SyncType.ALL]
 */
@Composable
// TODO: TO ANNOTATE WITH DEDICATED PROVIDER ANNOTATION
fun SyncTargetSelector(
    modifier: Modifier = Modifier,
    syncType: SyncType,
    title: String,
    initialSelectedTarget: PlatformFile? = null,
    unselectedTargetLightResource: DrawableResource,
    unselectedTargetDarkResource: DrawableResource,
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

    AnimatedContent(
        modifier = modifier,
        targetState = target != null
    ) { isTargetSelected ->
        if (isTargetSelected) {
            SelectedContent(
                syncType = syncType,
                target = target!!,
                launcher = launcher
            )
        } else {
            UnselectedTarget(
                title = title,
                lightResource = unselectedTargetLightResource,
                darkResource = unselectedTargetDarkResource,
                size = unselectedTargetResourceSize,
                onClick = { launcher.launch() }
            )
        }
    }
}

/**
 * Section used to display the selected source or destination folder
 *
 * @param syncType The source or destination role represented by the selected folder
 * @param target The selected synchronization folder
 * @param launcher The directory-picker launcher used to change the selection
 *
 * @throws IllegalStateException if [syncType] is neither [SyncType.SOURCE] nor [SyncType.DESTINATION]
 */
@Composable
private fun SelectedContent(
    syncType: SyncType,
    target: PlatformFile,
    launcher: PickerResultLauncher
) {
    when (syncType) {
        SOURCE -> {
            FromSelectedTarget(
                target = target,
                onClick = { launcher.launch() }
            )
        }

        DESTINATION -> {
            ToSelectedTarget(
                target = target,
                onClick = { launcher.launch() }
            )
        }

        else -> throw IllegalStateException("Invalid type of sync")
    }
}

/**
 * Section used to display source loading, file count, size, and estimated synchronization time
 *
 * @param modifier The modifier to apply to the component
 * @param target The selected source folder
 * @param onClick The callback invoked to change the source selection when synchronization is inactive
 */
@Composable
private fun FromSelectedTarget(
    modifier: Modifier = Modifier,
    target: PlatformFile,
    onClick: () -> Unit
) {
    val localDashboardScreen = LocalDashboardScreen.current
    val viewModel = localDashboardScreen.viewModel
    val syncingState by viewModel.syncingState.collectAsStateWithLifecycle()

    SelectedTargetCard(
        modifier = modifier,
        enabled = !syncingState.isSyncing,
        onClick = onClick,
        target = target
    ) {
        AnimatedContent(
            targetState = syncingState.isLoadingSyncingContent
        ) { isLoading ->
            if (isLoading)
                LoadingTargetContent()
            else {

                LazyVerticalGrid(
                    modifier = Modifier
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    columns = GridCells.Adaptive(
                        minSize = 200.dp
                    )
                ) {
                    item {
                        StatInfo(
                            icon = Files,
                            header = Res.string.total_files,
                            value = syncingState.totalFilesCount
                        )
                    }

                    item {
                        StatInfo(
                            icon = Package,
                            header = Res.string.size_amount,
                            value = HumanReadable.fileSize(
                                bytes = syncingState.sizeAmount
                            )
                        )
                    }

                    item {
                        val estimatedTime = syncingState.estimatedTime

                        StatInfo(
                            icon = Clock,
                            header = Res.string.estimated_time,
                            value = if (estimatedTime < 0)
                                "TBD"
                            else {
                                HumanReadable.duration(
                                    duration = estimatedTime.seconds
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Section used to display destination progress and processed file counts
 *
 * @param modifier The modifier to apply to the component
 * @param target The selected destination folder
 * @param onClick The callback invoked to change the destination selection when synchronization is inactive
 */
@Composable
private fun ToSelectedTarget(
    modifier: Modifier = Modifier,
    target: PlatformFile,
    onClick: () -> Unit
) {
    val localDashboardScreen = LocalDashboardScreen.current
    val viewModel = localDashboardScreen.viewModel
    val syncingState by viewModel.syncingState.collectAsStateWithLifecycle()

    SelectedTargetCard(
        modifier = modifier,
        enabled = !syncingState.isSyncing,
        onClick = onClick,
        target = target
    ) {
        LazyVerticalGrid(
            modifier = Modifier
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            columns = GridCells.Adaptive(
                minSize = 200.dp
            )
        ) {
            item {
                StatInfo(
                    icon = IconRotateClockwise2,
                    header = Res.string.synced_files,
                    value = syncingState.syncedFiles
                )
            }

            item {
                DynamicStatInfo(
                    modifier = Modifier
                        .fillMaxHeight(),
                    icon = TablerProgress,
                    header = Res.string.syncing_progress,
                ) {
                    val progress = syncingState.syncingProgress

                    Progress(
                        progress = if (!progress.isNaN())
                            progress
                        else
                            0f,
                        animation = ProgressAnimation.Tween,
                    )
                }
            }

            item {
                StatInfo(
                    icon = FilePlus,
                    header = Res.string.added_files,
                    value = syncingState.addedFiles
                )
            }

            item {
                StatInfo(
                    icon = FileMinus,
                    header = Res.string.removed_files,
                    value = syncingState.removedFiles
                )
            }

            item {
                StatInfo(
                    icon = FileOverwrite,
                    header = Res.string.overwritten_files,
                    value = syncingState.overwrittenFiles
                )
            }

            item {
                StatInfo(
                    icon = VscodeCodiconsSyncIgnored,
                    header = Res.string.ignored_files,
                    value = syncingState.ignoredFiles
                )
            }
        }
    }
}

/**
 * Component used to indicate that the selected source contents are being analyzed
 *
 * @param modifier The modifier to apply to the component
 */
@Composable
private fun LoadingTargetContent(
    modifier: Modifier = Modifier,
) {
    FirstPageProgressIndicator(
        modifier = modifier
    )
}

/**
 * Component used to display a selected folder header and its synchronization information
 *
 * @param modifier The modifier to apply to the component
 * @param enabled Whether folder selection can be changed by clicking the card
 * @param onClick The callback invoked when an enabled card is clicked
 * @param target The folder whose name is displayed
 * @param infoContent The synchronization information displayed below the folder header
 */
@Composable
private fun SelectedTargetCard(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    target: PlatformFile,
    infoContent: @Composable ColumnScope.() -> Unit
) {
    SelectorWrapper(
        modifier = modifier,
        enabled = enabled,
        onClick = onClick
    ) {
        CardHeader {
            val folderName = target.name

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LSyncInformativeIcon(
                    infoText = folderName,
                    imageVector = FolderOpen,
                    iconSize = 30.dp,
                )

                Text(
                    text = target.name,
                    variant = TextVariant.H2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        CardContent {
            infoContent()
        }
    }
}

/**
 * Component used to prompt folder selection with a themed illustration and title
 *
 * @param modifier The modifier to apply to the component
 * @param title The selection prompt to display
 * @param lightResource The illustration displayed in the light theme
 * @param darkResource The illustration displayed in the dark theme
 * @param size The size applied to the illustration
 * @param onClick The callback invoked when the selection card is clicked
 */
@Composable
private fun UnselectedTarget(
    modifier: Modifier = Modifier,
    title: String,
    lightResource: DrawableResource,
    darkResource: DrawableResource,
    size: Dp,
    onClick: () -> Unit
) {
    SelectorWrapper(
        modifier = modifier,
        onClick = onClick
    ) {
        EmptyState(
            containerModifier = Modifier
                .fillMaxSize(),
            resourceSize = size,
            verticalSpacing = 16.dp,
            useDarkResource = isDarkTheme(),
            lightResource = lightResource,
            darkResource = darkResource,
            title = title,
            titleStyle = EmptyStateTitle,
            contentDescription = title
        )
    }
}

/**
 * Component used to provide the shared interactive card for synchronization folder selectors
 *
 * @param modifier The modifier to apply to the component
 * @param enabled Whether the card accepts click actions
 * @param onClick The callback invoked when an enabled card is clicked
 * @param content The selector content displayed within the card
 */
@Composable
private fun SelectorWrapper(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        variant = CardVariant.Elevated,
        animation = CardAnimation.Hover,
        colors = CardColorValues(
            background = RikkaTheme.colors.secondary,
            border = RikkaTheme.colors.border,
            elevation = RikkaTheme.elevation.low,
        ),
        onClick = if (enabled) {
            onClick
        } else
            null,
        content = content
    )
}
