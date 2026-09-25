@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.ui.components.DebouncedTextField
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.historic_lsync_query
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoricLSync(
    modifier: Modifier = Modifier,
    previousLSync: PaginationState<Int, LSync>,
    onSearch: (String) -> Unit,
    onLSyncSelected: (LSync) -> Unit
) {
    Column (
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val email = remember { mutableStateOf("") }

        DebouncedTextField(
            modifier = Modifier
                .padding(
                    start = 16.dp,
                    end = responsiveAssignment(
                        onExpandedSizeClass = { 0.dp },
                        onMediumSizeClass = { 16.dp },
                        onCompactSizeClass = { 16.dp }
                    )
                ),
            value = email,
            label = "",
            placeholder = stringResource(Res.string.historic_lsync_query),
            onDebounce = { searchQuery ->
                onSearch(searchQuery)
            }
        )

        PreviousLSyncList(
            previousLSync = previousLSync,
            contentPadding =  PaddingValues(
                top = 6.dp,
                start = 16.dp,
                end = responsiveAssignment(
                    onExpandedSizeClass = { 0.dp },
                    onMediumSizeClass = { 16.dp },
                    onCompactSizeClass = { 16.dp }
                ),
                bottom = 16.dp
            ),
            onLSyncSelected = onLSyncSelected
        )
    }
}