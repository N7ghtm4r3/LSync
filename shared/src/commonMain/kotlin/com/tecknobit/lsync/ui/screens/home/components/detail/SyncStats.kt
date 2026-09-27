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
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.duration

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
                title = Res.string.duration,
                value = stats.duration
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                title = Res.string.duration,
                value = stats.duration
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                title = Res.string.duration,
                value = stats.duration
            )
        }

        item {
            LSyncStat(
                modifier = Modifier
                    .fillMaxWidth(),
                title = Res.string.duration,
                value = stats.duration
            )
        }
    }
}