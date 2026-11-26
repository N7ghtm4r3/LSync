package com.tecknobit.lsync.helpers.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.tecknobit.LSyncDatabase
import com.tecknobit.lsync.helpers.database.DatabaseManager.DATABASE_NAME
import java.util.Properties

/**
 * The `DatabaseDriverProvider` class is useful to supply the JDBC SQLite driver for the application database
 *
 * @author N7ghtm4r3 - Tecknobit
 */
@Suppress(names = ["EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING"])
internal actual class DatabaseDriverProvider actual constructor() {

    /**
     * Method used to obtain the JDBC SQLite database driver
     *
     * @param schema The application database schema contract
     *
     * @return the configured platform database driver as [SqlDriver]
     */
    actual suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver {
        val schemaSync = LSyncDatabase.Schema.synchronous()

        return JdbcSqliteDriver(
            url = "jdbc:sqlite:$DATABASE_NAME",
            properties = Properties(),
            schema = schemaSync
        )
    }

}
