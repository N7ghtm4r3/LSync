@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.annotations.ScreenSection
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.components.Section
import com.tecknobit.lsync.ui.screens.home.components.detail.SyncDevices
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.devices
import lsync.shared.generated.resources.no_selected_lsync
import lsync.shared.generated.resources.undraw_document_review_lfir
import org.jetbrains.compose.resources.stringResource
import xyz.junerver.compose.hooks.userequest.useRequest
import xyz.junerver.compose.hooks.utils.asBoolean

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
            cacheKey = lSyncId
            defaultParams = lSyncId
            refreshDeps = arrayOf(lSyncId)
        },
        requestFn = {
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
    ) {
        SyncDevicesSection(
            lSync = lSync
        )
    }
}

@Composable
@ScreenSection
private fun SyncDevicesSection(
    lSync: LSync,
) {
    Section(
        title = Res.string.devices,
        content = {
            SyncDevices(
                lSync = lSync
            )
        }
    )
}

@Composable
private fun NoLSyncAvailable() {
    val title = stringResource(Res.string.no_selected_lsync)

    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        resourceSize = responsiveAssignment(
            onExpandedSizeClass = { 300.dp },
            onMediumSizeClass = { 250.dp },
            onCompactSizeClass = { 225.dp }
        ),
        verticalSpacing = 16.dp,
        resource = Res.drawable.undraw_document_review_lfir,
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title
    )
}