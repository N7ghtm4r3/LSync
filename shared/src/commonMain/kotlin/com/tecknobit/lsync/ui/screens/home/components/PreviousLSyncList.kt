package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.NewPageProgressIndicator
import io.github.ahmad_hamwi.compose.pagination.PaginatedLazyColumn
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardFooter
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant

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

        },
        newPageProgressIndicator = {
            NewPageProgressIndicator()
        }
    ) {
        items(
            items = previousLSync.allItems!!,
            key = { lsync -> lsync.id }
        ) { lsync ->
            Card (
                modifier = Modifier
                    .animateItem()
                    .fillMaxWidth(),
            ) {
                CardHeader {
                    Text("Title", variant = TextVariant.H4)
                    Text("Description", variant = TextVariant.Muted)
                }
                CardContent {
                    Text("Main content here")
                }
                CardFooter {
                    Button(
                        onClick = {
                            onLSyncSelected(lsync)
                        }
                    ) {
                        Text("Action")
                    }
                }
            }
        }
    }
}