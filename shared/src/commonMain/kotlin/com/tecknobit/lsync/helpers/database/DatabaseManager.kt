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

/**
 * The `DatabaseManager` object allows to initialize the local database and execute database operations
 *
 * Call [createDatabase] before accessing the database through [queryDatabase] or [mutateDatabase]
 *
 * @author N7ghtm4r3 - Tecknobit
 */
object DatabaseManager {

    /**
     * `DATABASE_NAME` the filename used by the native and desktop database drivers
     */
    internal const val DATABASE_NAME = "lsync.db"

    /**
     * `driver` the platform SQL driver initialized by [createDatabase]
     */
    private lateinit var driver: SqlDriver

    /**
     * Method used to initialize the platform database driver and obtain the database instance
     *
     * @return the database configured with the platform driver and enum adapters as [LSyncDatabase]
     */
    suspend fun createDatabase(): LSyncDatabase {
        val databaseDriverProvider = DatabaseDriverProvider()
        driver = databaseDriverProvider.provideDriver(
            schema = LSyncDatabase.Schema
        )

        return obtainDatabase()
    }

    /**
     * Method used to execute a database query on the default dispatcher
     *
     * The callback determines the operation and its result. Transaction boundaries are owned by the callback
     *
     * @param T The result type of the database operation
     * @param usage The suspending operation to execute with the initialized database
     *
     * @return the value produced by [usage] as [T]
     */
    suspend fun <T> queryDatabase(
        usage: suspend (LSyncDatabase) -> T,
    ): T {
        val database = obtainDatabase()

        return withContext(Dispatchers.Default) {
            usage(database)
        }
    }

    /**
     * Method used to execute a database mutation on the default dispatcher
     *
     * The callback determines the operation and its result. Transaction boundaries are owned by the callback
     *
     * @param T The result type of the database operation
     * @param usage The suspending operation to execute with the initialized database
     *
     * @return the value produced by [usage] as [T]
     */
    suspend fun <T> mutateDatabase(
        usage: suspend (LSyncDatabase) -> T,
    ): T {
        val database = obtainDatabase()

        return withContext(Dispatchers.Default) {
            usage(database)
        }
    }

    /**
     * Method used to create a database facade using the initialized driver and enum adapters
     *
     * @return the database facade as [LSyncDatabase]
     */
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

/**
 * The `DatabaseDriverProvider` class is useful to supply a SQL driver for the current platform
 *
 * @author N7ghtm4r3 - Tecknobit
 */
@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect class DatabaseDriverProvider() {

    /**
     * Method used to obtain the platform SQL driver for the application database
     *
     * @param schema The schema describing the application database
     *
     * @return the platform database driver as [SqlDriver]
     */
    suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver

}