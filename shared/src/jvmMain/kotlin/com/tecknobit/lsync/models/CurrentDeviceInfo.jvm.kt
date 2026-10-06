@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

actual object CurrentDeviceInfo {

    private val desktopInfo = KInfoState().desktopInfo

    private val operatingSystem = desktopInfo.operatingSystem

    private val versionInfo = operatingSystem.versionInfo

    actual val deviceId: String = versionInfo.buildNumber ?: versionInfo
        .hashCode()
        .toHexString()

    actual val name: String = versionInfo.codeName ?: ""

    actual val deviceType: DeviceType = DeviceType.DESKTOP
}