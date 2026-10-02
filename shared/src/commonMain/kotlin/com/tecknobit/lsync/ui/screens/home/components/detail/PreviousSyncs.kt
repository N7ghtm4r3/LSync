@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.pushpal.jetlime.ItemsList
import com.pushpal.jetlime.JetLimeColumn
import com.pushpal.jetlime.JetLimeEvent
import com.pushpal.jetlime.JetLimeEventDefaults
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.components.history.LSyncHistoryRecordCard
import com.tecknobit.lsync.ui.screens.home.providers.LocalHomeScreen
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge

@Composable
fun PreviousSyncs(
    modifier: Modifier = Modifier,
    lSync: LSync,
) {
    val currentHomeScreen = LocalHomeScreen.current
    val viewModel = currentHomeScreen.viewModel

    LaunchedEffect(lSync.id) {
        // TODO: TO IMPLEMENT JetLimePaginatedColumn
        val previousSyncs = LSyncRepository.retrievePreviousSyncs(
            lSync = lSync
        )

        println(previousSyncs.data)
    }

    LSyncThemeBridge {
        JetLimeColumn(
            modifier = modifier,
            itemsList = ItemsList(
                items = emptyList<LSyncHistoryRecord>()
            ),
            key = { _, previousSync -> previousSync.id },
        ) { _, previousSync, position ->
            JetLimeEvent(
                style = JetLimeEventDefaults.eventStyle(
                    position = position,
                ),
            ) {
                LSyncHistoryRecordCard(
                    lSyncHistoryRecord = previousSync,
                    onClick = {
                        viewModel.selectSynchronization(
                            selectedSyncId = previousSync.id
                        )
                    }
                )
            }
        }
    }
}
