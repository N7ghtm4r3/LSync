package com.tecknobit.lsync.helpers.database.adapters

import app.cash.sqldelight.ColumnAdapter
import com.tecknobit.lsync.models.enums.SyncType

internal class SyncTypeAdapter : ColumnAdapter<SyncType, String> {

    override fun decode(databaseValue: String) = SyncType.valueOf(databaseValue)

    override fun encode(value: SyncType) = value.name

}