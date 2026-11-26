@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

/**
 * The `CurrentDeviceInfo` object allows to access device metadata on the web platform
 *
 * @author N7ghtm4r3 - Tecknobit
 */
actual object CurrentDeviceInfo {

    /**
     * `webInfo` the metadata source used to resolve the device details
     */
    private val webInfo = KInfoState().webInfo

    /**
     * `deviceId` the browser user-agent string used as the device identifier
     */
    actual val deviceId: String = webInfo.userAgent

    /**
     * `name` the device model supplied by the browser metadata
     */
    actual val name: String = webInfo.device.model

    /**
     * `deviceType` the platform category associated with this device
     */
    actual val deviceType: DeviceType = DeviceType.WEB

}