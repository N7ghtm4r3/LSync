package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.ui.theme.icons.FileMinus
import com.tecknobit.lsync.ui.theme.icons.FileOverwrite
import com.tecknobit.lsync.ui.theme.icons.FilePlus
import com.tecknobit.lsync.ui.theme.icons.Files
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.added_files
import lsync.shared.generated.resources.overwritten_files
import lsync.shared.generated.resources.removed_files
import lsync.shared.generated.resources.total_files
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset

/**
 * Section used to display the total file changes and the added, removed, and overwritten file counts
 *
 * @param modifier The modifier to apply to the component
 * @param diff The synchronization file-change counts to display
 */
@Composable
fun SyncDiff(
    modifier: Modifier = Modifier,
    diff: LSync.SyncDiff
) {
    LazyVerticalGrid(
        modifier = modifier
            .fillMaxWidth(),
        columns = GridCells.Adaptive(375.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(
            bottom = 5.dp
        )
    ) {
        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                icon = Files,
                title = Res.string.total_files,
                value = diff.totalFiles
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                accent = RikkaAccentPreset.Green,
                icon = FilePlus,
                title = Res.string.added_files,
                value = diff.addedFiles
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                accent = RikkaAccentPreset.Red,
                icon = FileMinus,
                title = Res.string.removed_files,
                value = diff.removedFiles
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                icon = FileOverwrite,
                title = Res.string.overwritten_files,
                value = diff.overwrittenFile
            )
        }
    }
}