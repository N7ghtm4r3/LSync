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
import com.tecknobit.lsync.ui.screens.home.data.LSync
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItem
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemContent
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemDescription
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemTitle
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnItemVariant

@Composable
fun PreviousLSyncList(
    modifier: Modifier = Modifier,
    previousLSync: SnapshotStateList<LSync>,
    onLSyncSelected: (LSync) -> Unit
) {
    LazyColumn (
        modifier = modifier
            .fillMaxSize()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(
            all = 16.dp
        )
    ) {
        items(
            items = previousLSync,
            key = { lsync -> lsync.test }
        ) { lsync ->
            ShadcnItem(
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