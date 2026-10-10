@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

/**
 * The `CurrentDeviceInfo` object allows to access device metadata on desktop
 *
 * @author N7ghtm4r3 - Tecknobit
 */
actual object CurrentDeviceInfo {

    /**
     * `desktopInfo` the desktop metadata used to resolve device details
     */
    private val desktopInfo = KInfoState().desktopInfo

    /**
     * `operatingSystem` the operating system metadata of the desktop device
     */
    private val operatingSystem = desktopInfo.operatingSystem

    /**
     * `versionInfo` the operating system version metadata used for the device identifier and name
     */
    private val versionInfo = operatingSystem.versionInfo

    /**
     * `deviceId` the operating system build number, or a hexadecimal hash of its version metadata
     */
    actual val deviceId: String = versionInfo.buildNumber ?: versionInfo
        .hashCode()
        .toHexString()

    /**
     * `name` the operating system code name, or an empty string when absent
     */
    actual val name: String = versionInfo.codeName ?: ""

    /**
     * `deviceType` the platform category associated with this device
     */
    actual val deviceType: DeviceType = DeviceType.DESKTOP
}