@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.lsync.models.enums.DeviceType

expect object CurrentDeviceInfo {

    val name: String

    val deviceType: DeviceType

}