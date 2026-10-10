@file:EnumUtils

package com.tecknobit.lsync.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.tecknobit.equinoxcore.annotations.EnumUtils
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.DeviceType.ANDROID
import com.tecknobit.lsync.models.enums.DeviceType.DESKTOP
import com.tecknobit.lsync.models.enums.DeviceType.WEB
import com.tecknobit.lsync.ui.theme.icons.Desktop
import com.tecknobit.lsync.ui.theme.icons.Globe
import com.tecknobit.lsync.ui.theme.icons.IPhone
import com.tecknobit.lsync.ui.theme.icons.PhoneAndroid

/**
 * Method used to resolve the representative icon for a device platform
 *
 * @receiver The platform category to represent
 *
 * @return the Android, desktop, or web icon for those categories, or the iPhone icon otherwise, as
 *     [ImageVector]
 */
@Returner
@Composable
fun DeviceType.resolveIcon(): ImageVector {
    return when (this) {
        ANDROID -> PhoneAndroid
        DESKTOP -> Desktop
        WEB -> Globe

        else -> IPhone
    }
}