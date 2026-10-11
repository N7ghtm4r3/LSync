@file:EnumUtils

package com.tecknobit.lsync.ui.utils

import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcore.annotations.EnumUtils
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.DeviceType.ANDROID
import com.tecknobit.lsync.models.enums.DeviceType.DESKTOP
import com.tecknobit.lsync.models.enums.DeviceType.WEB
import com.tecknobit.lsync.models.enums.SyncType
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset

@Returner
@Composable
fun SyncType.resolveAccentColor(): RikkaAccentPreset {
    return when (this) {
        SyncType.SOURCE -> RikkaAccentPreset.Blue

        SyncType.DESTINATION -> RikkaAccentPreset.Violet

        else -> RikkaAccentPreset.Green
    }
}

@Returner
@Composable
fun DeviceType.resolveAccentColor(): RikkaAccentPreset {
    return when (this) {
        ANDROID -> RikkaAccentPreset.Green
        DESKTOP -> RikkaAccentPreset.Default
        WEB -> RikkaAccentPreset.Violet

        else -> RikkaAccentPreset.Blue
    }
}