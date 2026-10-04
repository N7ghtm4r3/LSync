package com.tecknobit.lsync.helpers.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.tecknobit.LSyncDatabase
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.lsync.database.SyncDevice
import com.tecknobit.lsync.database.Synchronization
import com.tecknobit.lsync.helpers.database.adapters.DeviceTypeAdapter
import com.tecknobit.lsync.helpers.database.adapters.SyncTypeAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseManager {

    internal const val DATABASE_NAME = "lsync.db"

    private lateinit var driver: SqlDriver

    suspend fun createDatabase(): LSyncDatabase {
        val databaseDriverProvider = DatabaseDriverProvider()
        driver = databaseDriverProvider.provideDriver(
            schema = LSyncDatabase.Schema
        )

        return obtainDatabase()
    }

    suspend fun <T> queryDatabase(
        usage: suspend (LSyncDatabase) -> T,
    ): T {
        val database = obtainDatabase()

        return withContext(Dispatchers.Default) {
            usage(database)
        }
    }

    suspend fun <T> mutateDatabase(
        usage: suspend (LSyncDatabase) -> T,
    ): T {
        val database = obtainDatabase()

        return withContext(Dispatchers.Default) {
            usage(database)
        }
    }

    @Returner
    private fun obtainDatabase(): LSyncDatabase {
        return LSyncDatabase(
            driver = driver,
            SynchronizationAdapter = Synchronization.Adapter(
                typeAdapter = SyncTypeAdapter()
            ),
            SyncDeviceAdapter = SyncDevice.Adapter(
                typeAdapter = DeviceTypeAdapter()
            )
        )
    }

}

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect class DatabaseDriverProvider() {

    suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver

}