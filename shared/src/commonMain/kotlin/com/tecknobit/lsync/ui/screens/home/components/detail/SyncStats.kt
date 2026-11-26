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
import com.tecknobit.lsync.ui.theme.icons.Clock
import com.tecknobit.lsync.ui.theme.icons.Package
import com.tecknobit.lsync.ui.theme.icons.VscodeCodiconsSyncIgnored
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.duration
import lsync.shared.generated.resources.ignored_files
import lsync.shared.generated.resources.size
import nl.jacobras.humanreadable.HumanReadable
import kotlin.time.Duration.Companion.milliseconds

/**
 * Section used to display synchronization duration, source size, and skipped-file count
 *
 * @param modifier The modifier to apply to the component
 * @param stats The synchronization statistics to display
 */
@Composable
fun SyncStats(
    modifier: Modifier = Modifier,
    stats: LSync.SyncStats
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
                icon = Clock,
                title = Res.string.duration,
                value = HumanReadable.duration(
                    duration = stats.duration.milliseconds
                )
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                icon = Package,
                title = Res.string.size,
                value = HumanReadable.fileSize(
                    bytes = stats.size
                )
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                icon = VscodeCodiconsSyncIgnored,
                title = Res.string.ignored_files,
                value = HumanReadable.number(
                    number = stats.ignoredFiles
                )
            )
        }
    }
}