@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

actual object CurrentDeviceInfo {

    private val desktopInfo = KInfoState().desktopInfo

    private val operatingSystem = desktopInfo.operatingSystem

    actual val name: String = operatingSystem.versionInfo.codeName ?: ""

    actual val deviceType: DeviceType = DeviceType.DESKTOP
}