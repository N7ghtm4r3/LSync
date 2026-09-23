package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.NewPageProgressIndicator
import com.tecknobit.lsync.ui.screens.home.data.LSync
import io.github.ahmad_hamwi.compose.pagination.PaginatedLazyColumn
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItem
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemContent
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemDescription
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemTitle
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemVariant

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
        firstPageEmptyIndicator = {
            FirstPageProgressIndicator()
        },
        newPageProgressIndicator = {
            NewPageProgressIndicator()
        }
    ) {
        items(
            items = previousLSync.allItems!!,
            key = { lsync -> lsync.test }
        ) { lsync ->
            ShadcnItem(
                modifier = Modifier
                    .animateItem(),
                variant = ShadcnItemVariant.Outline,
                onClick = { onLSyncSelected(lsync) }
            ) {
                ShadcnItemContent {
                    ShadcnItemTitle("Jane Doe")

                    ShadcnItemDescription(lsync.test)
                }
            }
        }
    }
}