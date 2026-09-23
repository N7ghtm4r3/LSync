package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tecknobit.equinoxcompose.components.EmptyState
import com.tecknobit.lsync.ui.screens.home.data.LSync
import com.tecknobit.lsync.ui.theme.isDarkTheme
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.no_lsync_available

@Composable
fun LSyncDetail(
    lSync: LSync?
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

@Composable
private fun NoLSyncAvailable() {
    EmptyState(
        containerModifier = Modifier
            .fillMaxSize(),
        useDarkResource = isDarkTheme(),
        lightResource = Res.drawable.no_lsync_available,
        darkResource = Res.drawable.no_lsync_available,
        title = "",
        contentDescription = ""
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