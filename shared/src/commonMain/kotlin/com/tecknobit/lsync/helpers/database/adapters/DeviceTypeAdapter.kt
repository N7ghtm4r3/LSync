package com.tecknobit.lsync.helpers.database.adapters

import app.cash.sqldelight.ColumnAdapter
import com.tecknobit.lsync.models.enums.DeviceType

internal class DeviceTypeAdapter : ColumnAdapter<DeviceType, String> {

    override fun decode(databaseValue: String) = DeviceType.valueOf(databaseValue)

    override fun encode(value: DeviceType) = value.name

}