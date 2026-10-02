@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.ui.components.DebouncedTextField
import com.tecknobit.lsync.ui.components.SyncTypeMenu
import com.tecknobit.lsync.ui.components.TimeRangeMenu
import com.tecknobit.lsync.ui.components.history.LSyncHistory
import com.tecknobit.lsync.ui.screens.home.utils.computePaddingEnd
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.add
import lsync.shared.generated.resources.historic_lsync_query
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.fab.Fab
import zed.rainxch.rikkaui.components.ui.icon.RikkaIcons

@Composable
fun SyncHistory(
    modifier: Modifier = Modifier,
    historyRecords: PaginationState<Int, LSyncHistoryRecord>,
    onSearch: (String) -> Unit,
    onTypeSelected: (SyncType) -> Unit,
    onTimeRangeSelected: (TimeRange) -> Unit,
    onLSyncSelected: (LSyncHistoryRecord) -> Unit,
    onSyncAdd: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FiltersRow(
                onSearch = onSearch,
                onTypeSelected = onTypeSelected,
                onTimeRangeSelected = onTimeRangeSelected
            )

            LSyncHistory(
                lsyncHistory = historyRecords,
                contentPadding = PaddingValues(
                    top = 6.dp,
                    start = 16.dp,
                    end = computePaddingEnd(),
                    bottom = 16.dp
                ),
                onLSyncSelected = onLSyncSelected
            )
        }

        Fab(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = computePaddingEnd(),
                    bottom = 16.dp
                ),
            label = stringResource(Res.string.add),
            icon = RikkaIcons.Plus,
            onClick = onSyncAdd
        )
    }
}

@Composable
private fun FiltersRow(
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit,
    onTypeSelected: (SyncType) -> Unit,
    onTimeRangeSelected: (TimeRange) -> Unit,
) {
    Row (
        modifier = modifier
            .padding(
                start = 16.dp,
                end = responsiveAssignment(
                    onExpandedSizeClass = { 0.dp },
                    onMediumSizeClass = { 20.dp },
                    onCompactSizeClass = { 20.dp }
                )
            )
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column (
            modifier = Modifier
                .weight(1.7f)
        ) {
            val searchQuery = remember { mutableStateOf("") }

            DebouncedTextField(
                value = searchQuery,
                label = "",
                placeholder = stringResource(Res.string.historic_lsync_query),
                onDebounce = { searchQuery ->
                    onSearch(searchQuery)
                }
            )
        }

        Column(
            modifier = Modifier
                .weight(0.6f)
        ) {
            Row (
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                SyncTypeMenu(
                    onTypeSelected = onTypeSelected
                )

                TimeRangeMenu(
                    modifier = Modifier
                        .padding(
                            start = 10.dp
                        ),
                    onSelected = onTimeRangeSelected
                )
            }
        }
    }
}