package com.tecknobit.lsync.helpers.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.tecknobit.equinoxcore.utilities.AppContext
import com.tecknobit.lsync.helpers.database.DatabaseManager.DATABASE_NAME

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal actual class DatabaseDriverProvider actual constructor() {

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
