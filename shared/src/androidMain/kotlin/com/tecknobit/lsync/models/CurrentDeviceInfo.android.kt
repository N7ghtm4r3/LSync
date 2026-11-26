@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

/**
 * The `CurrentDeviceInfo` object allows to access device metadata on Android
 *
 * @author N7ghtm4r3 - Tecknobit
 */
actual object CurrentDeviceInfo {

    /**
     * `androidInfo` the metadata source used to resolve the device details
     */
    private val androidInfo = KInfoState().androidInfo

    /**
     * `deviceId` the identifier supplied by the Android metadata
     */
    actual val deviceId: String = androidInfo.id

    /**
     * `name` the device name supplied by the Android metadata
     */
    actual val name: String = androidInfo.device

    /**
     * `deviceType` the platform category associated with this device
     */
    actual val deviceType: DeviceType = DeviceType.ANDROID

}