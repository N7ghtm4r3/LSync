@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

/**
 * The `CurrentDeviceInfo` object allows to access device metadata on iOS
 *
 * @author N7ghtm4r3 - Tecknobit
 */
actual object CurrentDeviceInfo {

    /**
     * `iosInfo` the metadata source used to resolve the device details
     */
    private val iosInfo = KInfoState().iosInfo

    /**
     * `deviceId` the identifier supplied by the device metadata
     */
    actual val deviceId: String = iosInfo.identifierForVendor

    /**
     * `name` the device name supplied by the device metadata
     */
    actual val name: String = iosInfo.name

    /**
     * `deviceType` the platform category associated with this device
     */
    actual val deviceType: DeviceType = DeviceType.IOS
}
