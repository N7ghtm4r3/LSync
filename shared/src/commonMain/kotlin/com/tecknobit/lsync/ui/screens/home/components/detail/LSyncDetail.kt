package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.annotations.EmptyStateComponent
import com.tecknobit.equinoxcompose.annotations.ScreenSection
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.Section
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import com.tecknobit.lsync.ui.theme.isDarkTheme
import kotlinx.coroutines.delay
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.devices
import lsync.shared.generated.resources.diff
import lsync.shared.generated.resources.no_selected_lsync
import lsync.shared.generated.resources.previous_syncs
import lsync.shared.generated.resources.stats
import lsync.shared.generated.resources.undraw_document_review_lfir
import lsync.shared.generated.resources.undraw_document_review_lfir_dark
import org.jetbrains.compose.resources.stringResource
import xyz.junerver.compose.hooks.userequest.useRequest
import xyz.junerver.compose.hooks.utils.asBoolean
import zed.rainxch.rikkaui.components.ui.card.CardColorValues
import zed.rainxch.rikkaui.foundation.RikkaTheme
import kotlin.time.Duration.Companion.seconds

/**
 * `CACHE_TAG` the suffix combined with a synchronization identifier to distinguish cached detail requests
 */
private const val CACHE_TAG = "sync_detail"

/**
 * Section used to retrieve and display the selected synchronization details with loading and empty states
 *
 * @param lSyncId The synchronization identifier to retrieve, or `null` to display the empty state
 */
@Composable
fun LSyncDetail(
    lSyncId: String?
) {
    if(lSyncId == null) {
        NoLSyncAvailable()

        return
    }

    val (lSyncState, isLoadingState, errorState) = useRequest(
        optionsOf = {
            cacheKey = "$lSyncId-$CACHE_TAG"
            defaultParams = lSyncId
            refreshDeps = arrayOf(lSyncId)
        },
        requestFn = {
            delay(1.seconds)

            LSyncRepository.retrieveLSync(
                lSyncId = lSyncId
            )
        }
    )
    val lSync by lSyncState
    val isLoading by isLoadingState
    val error by errorState

    Column (
        modifier = Modifier
            .fillMaxSize()
    ) {
        when {
            isLoading.asBoolean() -> FirstPageProgressIndicator()

            error.asBoolean() -> NoLSyncAvailable()

            lSync.asBoolean() -> {
                LSyncAvailable(
                    lSync = lSync!!
                )
            }
        }
    }
}

/**
 * Section used to display the synchronization devices, statistics, file changes, and related-history sections
 *
 * @param lSync The synchronization whose details are displayed
 */
@Composable
private fun LSyncAvailable(
    lSync: LSync
) {
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(
                all = 16.dp
            )
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SyncDevicesSection(
            lSync = lSync
        )

        SyncStatSection(
            lSync = lSync
        )

        SyncDiffSection(
            lSync = lSync
        )

        PreviousSyncsHistory(
            lSync = lSync
        )
    }
}

/**
 * Section used to display the synchronization devices and their folder paths
 *
 * @param lSync The synchronization whose details are displayed
 */
@Composable
@ScreenSection
private fun SyncDevicesSection(
    lSync: LSync,
) {
    Section(
        title = Res.string.devices,
        content = {
            SyncDevices(
                modifier = Modifier
                    .heightIn(
                        max = 750.dp
                    ),
                lSync = lSync
            )
        }
    )
}

/**
 * Section used to display the synchronization duration, source size, and skipped-file count
 *
 * @param lSync The synchronization whose details are displayed
 */
@Composable
@ScreenSection
private fun SyncStatSection(
    lSync: LSync,
) {
    Section(
        title = Res.string.stats,
        content = {
            SyncStats(
                modifier = Modifier
                    .heightIn(
                        max = 750.dp
                    ),
                stats = lSync.stats
            )
        }
    )
}

/**
 * Section used to display the synchronization file-change counts
 *
 * @param lSync The synchronization whose details are displayed
 */
@Composable
@ScreenSection
private fun SyncDiffSection(
    lSync: LSync,
) {
    Section(
        title = Res.string.diff,
        content = {
            SyncDiff(
                modifier = Modifier
                    .heightIn(
                        max = 750.dp
                    ),
                diff = lSync.diff
            )
        }
    )
}

/**
 * Section used to display the related synchronization history area
 *
 * @param lSync The synchronization whose details are displayed
 */
@Composable
@ScreenSection
private fun PreviousSyncsHistory(
    lSync: LSync,
) {
    Section(
        title = Res.string.previous_syncs,
        content = {
            PreviousSyncs(
                modifier = Modifier
                    .heightIn(
                        max = 750.dp
                    ),
                lSync = lSync
            )
        }
    )
}

/**
 * The empty-state content displayed when synchronization details are unavailable
 */
@Composable
@EmptyStateComponent
private fun NoLSyncAvailable() {
    val title = stringResource(Res.string.no_selected_lsync)

    EmptyState(
        containerModifier = Modifier
            .padding(
                vertical = 16.dp
            )
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        resourceSize = responsiveAssignment(
            onExpandedSizeClass = { 300.dp },
            onMediumSizeClass = { 250.dp },
            onCompactSizeClass = { 225.dp }
        ),
        verticalSpacing = 16.dp,
        lightResource = Res.drawable.undraw_document_review_lfir,
        darkResource = Res.drawable.undraw_document_review_lfir_dark,
        useDarkResource = isDarkTheme(),
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title
    )
}

/**
 * `DetailCardColors` the current application colors and flat elevation used by synchronization detail cards
 */
internal val DetailCardColors: CardColorValues
    @Composable get() = CardColorValues(
        background = RikkaTheme.colors.secondary,
        border = RikkaTheme.colors.border,
        elevation = 0.dp,
    )
