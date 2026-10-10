package com.tecknobit.lsync.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import com.tecknobit.lsync.ui.theme.icons.DestinationDevice
import com.tecknobit.lsync.ui.theme.icons.SimpleIconsLocal
import com.tecknobit.lsync.ui.theme.icons.SourceDevice
import com.tecknobit.lsync.ui.utils.prettyName
import com.tecknobit.lsync.ui.utils.resolveAccentColor

/**
 * Representative icon based on the synchronization role
 *
 * @param modifier The modifier supplied for the component
 * @param type The synchronization role represented by the icon
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncTypeIcon(
    modifier: Modifier = Modifier,
    type: SyncType
) {
    LSyncInformativeIcon(
        accent = type.resolveAccentColor(),
        imageVector = when (type) {
            SOURCE -> SourceDevice

            DESTINATION -> DestinationDevice

            else -> SimpleIconsLocal
        },
        infoText = type.prettyName(),
    )
}