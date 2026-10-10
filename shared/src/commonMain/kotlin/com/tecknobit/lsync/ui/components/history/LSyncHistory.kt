package com.tecknobit.lsync.ui.components.history

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.annotations.EmptyStateComponent
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.NewPageProgressIndicator
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import com.tecknobit.lsync.ui.theme.isDarkTheme
import io.github.ahmad_hamwi.compose.pagination.PaginatedLazyColumn
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.no_syncs_available
import lsync.shared.generated.resources.undraw_files_missing_ntwe
import lsync.shared.generated.resources.undraw_files_missing_ntwe_dark
import org.jetbrains.compose.resources.stringResource

/**
 * Component used to display paginated synchronization history with loading and empty states
 *
 * @param modifier The modifier to apply to the component
 * @param contentPadding The padding applied around the history items
 * @param lsyncHistory The pagination state supplying history records and page requests
 * @param onLSyncSelected The callback invoked when a history record is selected
 */
@Composable
fun LSyncHistory(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    lsyncHistory: PaginationState<Int, LSyncHistoryRecord>,
    onLSyncSelected: (LSyncHistoryRecord) -> Unit
) {
    PaginatedLazyColumn(
        modifier = modifier
            .fillMaxSize()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        paginationState = lsyncHistory,
        contentPadding = contentPadding,
        firstPageProgressIndicator = {
            FirstPageProgressIndicator()
        },
        firstPageEmptyIndicator = {
            NoHistoryAvailable()
        },
        newPageProgressIndicator = {
            NewPageProgressIndicator()
        }
    ) {
        items(
            items = lsyncHistory.allItems!!,
            key = { lsync -> lsync.id }
        ) { lsync ->
            LSyncHistoryRecordCard(
                modifier = Modifier
                    .animateItem(),
                lSyncHistoryRecord = lsync,
                onClick = {
                    onLSyncSelected(lsync)
                },
            )
        }
    }
}

/**
 * The empty-state content displayed when no synchronization history is available
 */
@Composable
@EmptyStateComponent
private fun NoHistoryAvailable() {
    val title = stringResource(Res.string.no_syncs_available)

    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        resourceSize = responsiveAssignment(
            onExpandedSizeClass = { 325.dp },
            onMediumSizeClass = { 275.dp },
            onCompactSizeClass = { 250.dp }
        ),
        verticalSpacing = 16.dp,
        lightResource = Res.drawable.undraw_files_missing_ntwe,
        darkResource = Res.drawable.undraw_files_missing_ntwe_dark,
        useDarkResource = isDarkTheme(),
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title
    )
}
