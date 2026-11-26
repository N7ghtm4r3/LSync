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

/**
 * Method used to resolve the accent preset for a synchronization role
 *
 * @receiver The synchronization role to represent
 *
 * @return the blue preset for [SyncType.SOURCE], violet for [SyncType.DESTINATION], or green for other roles,
 *     as [RikkaAccentPreset]
 */
@Returner
@Composable
fun SyncType.resolveAccentColor(): RikkaAccentPreset {
    return when (this) {
        SyncType.SOURCE -> RikkaAccentPreset.Blue

        SyncType.DESTINATION -> RikkaAccentPreset.Violet

        else -> RikkaAccentPreset.Green
    }
}

/**
 * Method used to resolve the accent preset for a device platform
 *
 * @receiver The platform category to represent
 *
 * @return the preset assigned to the platform category as [RikkaAccentPreset]
 */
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