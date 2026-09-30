@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.DeviceType

expect object CurrentDeviceInfo {

    val deviceId: String

    val name: String

    val deviceType: DeviceType

}

fun CurrentDeviceInfo.isCurrentDevice(
    deviceId: String,
): Boolean {
    return this.deviceId == deviceId
}