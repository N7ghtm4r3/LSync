package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Component used to provide the platform action for creating a synchronization
 *
 * @param modifier The modifier supplied for the component
 * @param onSyncAdd The callback associated with the add-synchronization action
 */
@Composable
internal actual fun NewSyncButton(
    modifier: Modifier,
    onSyncAdd: () -> Unit
) {
    /* no-op */
}