package com.tecknobit.lsync.helpers.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.tecknobit.equinoxcore.utilities.AppContext
import com.tecknobit.lsync.helpers.database.DatabaseManager.DATABASE_NAME

/**
 * The `DatabaseDriverProvider` class is useful to supply the Android SQLite driver for the application
 * database
 *
 * @author N7ghtm4r3 - Tecknobit
 */
@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal actual class DatabaseDriverProvider actual constructor() {

    /**
     * Method used to obtain the Android SQLite database driver
     *
     * @param schema The application database schema contract
     *
     * @return the configured platform database driver as [SqlDriver]
     */
    actual suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver {
        val context = AppContext.get()
        val schemaSync = schema.synchronous()

        return AndroidSqliteDriver(
            schema = schemaSync,
            context = context,
            name = DATABASE_NAME
        )
    }

}
