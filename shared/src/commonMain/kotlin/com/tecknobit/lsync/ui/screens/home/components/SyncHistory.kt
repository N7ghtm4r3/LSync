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
import lsync.shared.generated.resources.historic_lsync_query
import org.jetbrains.compose.resources.stringResource

/**
 * Section used to display synchronization history with search, role and time filters, and an add action
 *
 * @param modifier The modifier to apply to the component
 * @param historyRecords The pagination state supplying synchronization history
 * @param onSearch The callback invoked after the search query debounce elapses
 * @param onTypeSelected The callback invoked when a synchronization role is selected
 * @param onTimeRangeSelected The callback invoked when a history time window is selected
 * @param onLSyncSelected The callback invoked when a synchronization record is selected
 * @param onSyncAdd The callback associated with the platform add-synchronization action
 */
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

        NewSyncButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = computePaddingEnd(),
                    bottom = 16.dp
                ),
            onSyncAdd = onSyncAdd
        )
    }
}

/**
 * Component used to provide the platform action for creating a synchronization
 *
 * @param modifier The modifier to apply to the component
 * @param onSyncAdd The callback associated with the add-synchronization action
 */
@Composable
internal expect fun NewSyncButton(
    modifier: Modifier = Modifier,
    onSyncAdd: () -> Unit
)

/**
 * Section used to display the debounced device-name search and history filter menus
 *
 * @param modifier The modifier to apply to the component
 * @param onSearch The callback invoked after the search query debounce elapses
 * @param onTypeSelected The callback invoked when a synchronization role is selected
 * @param onTimeRangeSelected The callback invoked when a history time window is selected
 */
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