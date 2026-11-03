package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.pushpal.jetlime.ItemsList
import com.pushpal.jetlime.JetLimeColumn
import com.pushpal.jetlime.JetLimeEvent
import com.pushpal.jetlime.JetLimeEventDefaults
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.history.LSyncHistoryRecordCard
import com.tecknobit.lsync.ui.screens.home.providers.LocalHomeScreen
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge
import xyz.junerver.compose.hooks.userequest.useRequest
import xyz.junerver.compose.hooks.utils.asBoolean

/**
 * `CACHE_TAG` the suffix combined with a synchronization identifier to distinguish cached history requests
 */
private const val CACHE_TAG = "previous_syncs"

/**
 * Section used to retrieve and display the first history page for the same source and destination device names
 *
 * The selected synchronization is excluded. Requests are cached by synchronization identifier, and a progress
 * indicator is displayed while loading
 *
 * @param modifier The modifier to apply to the component
 * @param lSync The synchronization used to request related device-pair history
 */
@Composable
// TODO: TO ANNOTATE WITH DEDICATED PROVIDER ANNOTATION
fun PreviousSyncs(
    modifier: Modifier = Modifier,
    lSync: LSync,
) {
    val lSyncId = lSync.id
    val (previousSyncsState, isLoadingState) = useRequest(
        optionsOf = {
            cacheKey = "$lSyncId-$CACHE_TAG"
            defaultParams = lSyncId
            refreshDeps = arrayOf(lSyncId)
        },
        requestFn = {
            LSyncRepository.retrievePreviousSyncs(
                lSync = lSync
            )
        }
    )
    val previousSyncs by previousSyncsState
    val isLoading by isLoadingState

    LSyncThemeBridge {
        when {
            isLoading.asBoolean() -> {
                FirstPageProgressIndicator()
            }

            previousSyncs.asBoolean() -> {
                PreviousSyncsContent(
                    modifier = modifier,
                    previousSyncs = previousSyncs!!
                )
            }
        }
    }
}

/**
 * Section used to display synchronization history records as a selectable timeline
 *
 * Selecting a record updates the selected synchronization in the viewmodel supplied by [LocalHomeScreen].
 * Only records in the supplied page are displayed; additional pages are not requested
 *
 * @param modifier The modifier to apply to the timeline
 * @param previousSyncs The history page containing the records to display in their supplied order
 */
@Composable
// TODO: TO ANNOTATE WITH DEDICATED PROVIDER ANNOTATION
private fun PreviousSyncsContent(
    modifier: Modifier = Modifier,
    previousSyncs: PaginatedResponse<LSyncHistoryRecord>
) {
    val currentHomeScreen = LocalHomeScreen.current
    val viewModel = currentHomeScreen.viewModel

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