@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.equinoxcore.annotations.Attachment
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.home.data.LSync
import com.tecknobit.lsync.ui.theme.icons.MaterialIconsArrowBackIos
import com.tecknobit.lsync.ui.theme.isDarkTheme
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnButton
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnIcon
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme
import kotlinx.coroutines.delay
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.no_lsync_available
import lsync.shared.generated.resources.no_selected_lsync
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun LSyncDetail(
    lSyncId: String?,
    onBack: () -> Unit
) {
    var lSync by retain { mutableStateOf<LSync?>(null) }
    LaunchedEffect(lSyncId) {
        lSync = retrieveLSync(
            lSyncId = lSyncId
        )
    }

    Column (
        modifier = Modifier
            .fillMaxSize()
    ) {
        AnimatedContent(
            targetState = lSync != null
        ) { isAvailable ->
            if(isAvailable) {
                LSyncAvailable(
                    lSync = lSync,
                    onBack = {
                        lSync = null

                        onBack()
                    }
                )
            } else
                NoLSyncAvailable()
        }
    }
}

@Attachment
private suspend fun retrieveLSync(
    lSyncId: String?,
): LSync? {
    if(lSyncId == null)
        return null

    return LSyncRepository.retrieveLSync(
        lSyncId = lSyncId
    )
}

@Composable
private fun LSyncAvailable(
    lSync: LSync?,
    onBack: () -> Unit
) {
    if(lSync == null)
        return

    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(
                vertical = 16.dp
            )
    ) {
        ShadcnButton(
            onClick = { onBack() }
        ) {
            ShadcnIcon(
                imageVector = MaterialIconsArrowBackIos
            )
        }
    }
}

@Composable
private fun NoLSyncAvailable() {
    val title = stringResource(Res.string.no_selected_lsync)

    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        useDarkResource = isDarkTheme(),
        resourceSize = responsiveAssignment(
            onExpandedSizeClass = { 250.dp },
            onMediumSizeClass = { 200.dp },
            onCompactSizeClass = { 175.dp }
        ),
        verticalSpacing = 16.dp,
        lightResource = Res.drawable.no_lsync_available,
        darkResource = Res.drawable.no_lsync_available,
        title = title,
        titleStyle = ShadcnTheme.current.typography.titleSmall,
        contentDescription = title
    )
}