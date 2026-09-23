package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.lsync.ui.screens.home.data.LSync
import com.tecknobit.lsync.ui.theme.isDarkTheme
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.no_lsync_available
import lsync.shared.generated.resources.no_selected_lsync
import org.jetbrains.compose.resources.stringResource

@Composable
fun LSyncDetail(
    lSync: LSync?
) {
    Column (
        modifier = Modifier
            .fillMaxSize()
    ) {
        AnimatedContent(
            targetState = lSync != null
        ) { isAvailable ->
            if(isAvailable) {
                LSyncAvailable(
                    lSync = lSync!!
                )
            } else {
                NoLSyncAvailable()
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


@Composable
private fun LSyncAvailable(
    lSync: LSync
) {
    Text(
        text = lSync.test
    )
}