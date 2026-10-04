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
import com.tecknobit.lsync.ui.theme.icons.FileOverwrite
import com.tecknobit.lsync.ui.theme.icons.Package
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.duration
import lsync.shared.generated.resources.overwritten_files
import lsync.shared.generated.resources.size
import nl.jacobras.humanreadable.HumanReadable
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SyncStats(
    modifier: Modifier = Modifier,
    stats: LSync.SyncStats
) {
    LazyVerticalGrid(
        modifier = modifier
            .fillMaxWidth(),
        columns = GridCells.FixedSize(400.dp),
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
                icon = FileOverwrite,
                title = Res.string.overwritten_files,
                value = stats.overwrittenFile
            )
        }
    }
}