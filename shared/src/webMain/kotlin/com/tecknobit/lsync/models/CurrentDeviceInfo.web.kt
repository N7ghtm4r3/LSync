@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.tecknobit.lsync.models

import com.tecknobit.kinfo.KInfoState
import com.tecknobit.lsync.models.enums.DeviceType

actual object CurrentDeviceInfo {

    private val webInfo = KInfoState().webInfo

    actual val deviceId: String = webInfo.userAgent

    actual val name: String = webInfo.device.model

    actual val deviceType: DeviceType = DeviceType.WEB

}