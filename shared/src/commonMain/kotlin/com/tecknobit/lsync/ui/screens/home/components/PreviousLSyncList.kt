package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.NewPageProgressIndicator
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import io.github.ahmad_hamwi.compose.pagination.PaginatedLazyColumn
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.no_syncs_available
import lsync.shared.generated.resources.undraw_files_missing_ntwe
import org.jetbrains.compose.resources.stringResource

@Composable
fun PreviousLSyncList(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    previousLSync: PaginationState<Int, LSync>,
    onLSyncSelected: (LSync) -> Unit
) {
    PaginatedLazyColumn (
        modifier = modifier
            .fillMaxSize()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        paginationState = previousLSync,
        contentPadding = contentPadding,
        firstPageProgressIndicator = {
            FirstPageProgressIndicator()
        },
        firstPageEmptyIndicator = {
            NoPreviousSyncAvailable()
        },
        newPageProgressIndicator = {
            NewPageProgressIndicator()
        }
    ) {
        items(
            items = previousLSync.allItems!!,
            key = { lsync -> lsync.id }
        ) { lsync ->
            LSyncCard(
                modifier = Modifier
                    .animateItem(),
                lSync = lsync,
                onClick = {
                    onLSyncSelected(lsync)
                },
            )
        }
    }
}

@Composable
private fun NoPreviousSyncAvailable() {
    val title = stringResource(Res.string.no_syncs_available)

    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        resourceSize = responsiveAssignment(
            onExpandedSizeClass = { 275.dp },
            onMediumSizeClass = { 225.dp },
            onCompactSizeClass = { 200.dp }
        ),
        verticalSpacing = 16.dp,
        resource = Res.drawable.undraw_files_missing_ntwe,
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title
    )
}