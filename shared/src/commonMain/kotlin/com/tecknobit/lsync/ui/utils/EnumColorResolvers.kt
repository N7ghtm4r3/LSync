@file:EnumUtils

package com.tecknobit.lsync.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.tecknobit.equinoxcore.annotations.EnumUtils
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.lsync.models.enums.SyncType
import zed.rainxch.rikkaui.foundation.RikkaAccent
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Returner
@Composable
fun SyncType.resolveColor(): Color {
    return when (this) {
        SyncType.SOURCE -> RikkaTheme.colors.primary
        SyncType.DESTINATION -> RikkaAccent.Violet.primary
    }
}

@Returner
@Composable
fun SyncType.resolveAccentColor(): RikkaAccentPreset {
    return when (this) {
        SyncType.SOURCE -> RikkaAccentPreset.Blue
        SyncType.DESTINATION -> RikkaAccentPreset.Violet
    }
}