@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pushpal.jetlime.ItemsList
import com.pushpal.jetlime.JetLimeColumn
import com.pushpal.jetlime.JetLimeEvent
import com.pushpal.jetlime.JetLimeEventDefaults
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.ui.components.history.LSyncHistoryRecordCard
import com.tecknobit.lsync.ui.screens.home.providers.LocalHomeScreen
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge
import kotlin.random.Random
import kotlin.uuid.Uuid

@Composable
fun PreviousSyncs(
    modifier: Modifier = Modifier,
    lSync: LSync,
) {
    val currentHomeScreen = LocalHomeScreen.current
    val viewModel = currentHomeScreen.viewModel

    // TODO: TO IMPLEMENT JetLimePaginatedColumn
    val previousSyncs = PaginatedResponse(
        data = List(Random.nextInt(100)) {
            LSyncHistoryRecord(
                id = Uuid.random().toHexString(),
                type = SyncType.entries[Random.nextInt(SyncType.entries.size)],
                sourceDevice = LSync.SyncDevice(
                    deviceName = "SourceDevice $it",
                    folder = "source folder",
                    type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)],
                    deviceId = Uuid.random().toHexString(),
                ),
                destinationDevice = LSync.SyncDevice(
                    deviceName = "DestinationDevice $it",
                    folder = "dest folder",
                    type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)],
                    deviceId = Uuid.random().toHexString(),
                ),
                timestamp = TimeFormatter.currentTimestamp()
            )
        },
        page = 1,
        pageSize = 10,
        isLastPage = false
    )

    LSyncThemeBridge {
        JetLimeColumn(
            modifier = modifier,
            itemsList = ItemsList(
                items = previousSyncs.data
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
