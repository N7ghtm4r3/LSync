@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.components.FirstPageProgressIndicator
import com.tecknobit.lsync.ui.theme.EmptyStateTitle
import com.tecknobit.lsync.ui.theme.icons.MaterialIconsArrowBackIos
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.nav_back
import lsync.shared.generated.resources.no_selected_lsync
import lsync.shared.generated.resources.undraw_document_review_lfir
import org.jetbrains.compose.resources.stringResource
import xyz.junerver.compose.hooks.userequest.useRequest
import xyz.junerver.compose.hooks.utils.asBoolean
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardFooter
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
fun LSyncDetail(
    lSyncId: String?,
    onBack: () -> Unit
) {
    if(lSyncId == null) {
        NoLSyncAvailable()

        return
    }

    val (lSyncState, isLoadingState, errorState) = useRequest(
        optionsOf = {
            cacheKey = lSyncId
            defaultParams = lSyncId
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
                    lSync = lSync!!,
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
private fun LSyncAvailable(
    lSync: LSync,
    onBack: () -> Unit
) {
    Column (
        modifier = Modifier
            .fillMaxSize()
    ) {
        Button(
            onClick = onBack
        ) {
            Icon(
                modifier = Modifier
                    .size(20.dp),
                imageVector = MaterialIconsArrowBackIos,
                contentDescription = null,
                tint = RikkaTheme.colors.onPrimary
            )

            Text(
                text = stringResource(Res.string.nav_back)
            )
        }

        Card (
            modifier = Modifier
                .fillMaxWidth(),
            variant = CardVariant.Elevated,
            animation = CardAnimation.Press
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
                    }
                ) {
                    Text("Action")
                }
            }
        }
    }
}

@Composable
private fun NoLSyncAvailable() {
    val title = stringResource(Res.string.no_selected_lsync)

    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        resourceSize = responsiveAssignment(
            onExpandedSizeClass = { 275.dp },
            onMediumSizeClass = { 225.dp },
            onCompactSizeClass = { 200.dp }
        ),
        verticalSpacing = 16.dp,
        resource = Res.drawable.undraw_document_review_lfir,
        title = title,
        titleStyle = EmptyStateTitle,
        contentDescription = title
    )
}