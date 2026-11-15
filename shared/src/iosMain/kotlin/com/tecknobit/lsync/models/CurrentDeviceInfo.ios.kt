@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

actual object CurrentDeviceInfo {

    private val iosInfo = KInfoState().iosInfo

    actual val deviceId: String = iosInfo.identifierForVendor

    actual val name: String = iosInfo.name

    actual val deviceType: DeviceType = DeviceType.IOS
}