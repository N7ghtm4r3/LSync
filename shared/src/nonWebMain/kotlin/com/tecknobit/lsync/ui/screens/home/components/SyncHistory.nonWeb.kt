package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.add
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.fab.Fab
import zed.rainxch.rikkaui.components.ui.icon.RikkaIcons

@Composable
internal actual fun NewSyncButton(
    modifier: Modifier,
    onSyncAdd: () -> Unit
) {
    Fab(
        modifier = modifier,
        label = stringResource(Res.string.add),
        icon = RikkaIcons.Plus,
        onClick = onSyncAdd
    )
}