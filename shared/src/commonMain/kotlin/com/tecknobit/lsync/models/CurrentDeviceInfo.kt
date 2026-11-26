@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.DeviceType

/**
 * The `CurrentDeviceInfo` object allows to access platform-provided device metadata
 *
 * @author N7ghtm4r3 - Tecknobit
 */
expect object CurrentDeviceInfo {

    /**
     * `deviceId` the identifier supplied by the platform metadata
     */
    val deviceId: String

    /**
     * `name` the name supplied by the platform metadata
     */
    val name: String

    /**
     * `deviceType` the platform category of the current device
     */
    val deviceType: DeviceType

}

/**
 * Method used to check whether an identifier matches the current device metadata
 *
 * @param deviceId The identifier to compare with the current device identifier
 *
 * @return whether the identifiers match as [Boolean]
 */
fun CurrentDeviceInfo.isCurrentDevice(
    deviceId: String,
): Boolean {
    return this.deviceId == deviceId
}