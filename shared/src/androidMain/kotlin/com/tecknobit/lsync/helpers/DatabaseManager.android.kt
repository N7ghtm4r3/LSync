package com.tecknobit.lsync.helpers

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.tecknobit.equinoxcore.utilities.AppContext

actual suspend fun provideDbDriver(
    schema: SqlSchema<QueryResult.AsyncValue<Unit>>
): SqlDriver {
    val context = AppContext.get()
    val schemaSync = schema.synchronous()

    return AndroidSqliteDriver(
        schema = schemaSync,
        context = context,
        name = DATABASE_NAME
    )
}