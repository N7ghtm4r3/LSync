package com.tecknobit.lsync.helpers.database.adapters

import app.cash.sqldelight.ColumnAdapter
import com.tecknobit.lsync.models.enums.SyncType

/**
 * The `SyncTypeAdapter` class is useful to map [SyncType] values to their stored enum names
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @see ColumnAdapter
 */
internal class SyncTypeAdapter : ColumnAdapter<SyncType, String> {

    /**
     * Method used to decode a stored enum name
     *
     * @param databaseValue The exact name of a [SyncType] entry
     *
     * @return the matching enum entry as [SyncType]
     *
     * @throws IllegalArgumentException if the stored name does not identify an enum entry
     */
    override fun decode(databaseValue: String) = SyncType.valueOf(databaseValue)

    /**
     * Method used to encode an enum entry using its name
     *
     * @param value The enum entry to store
     *
     * @return the entry name as [String]
     */
    override fun encode(value: SyncType) = value.name

}