@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

actual object CurrentDeviceInfo {

    private val androidInfo = KInfoState().androidInfo

    actual val deviceId: String = androidInfo.id

    actual val name: String = androidInfo.device

    actual val deviceType: DeviceType = DeviceType.ANDROID

}