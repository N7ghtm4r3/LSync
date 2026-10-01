package com.tecknobit.lsync.helpers

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.tecknobit.LSyncDatabase
import java.util.Properties

actual suspend fun provideDbDriver(
    schema: SqlSchema<QueryResult.AsyncValue<Unit>>
): SqlDriver {
    val schemaSync = LSyncDatabase.Schema.synchronous()

    return JdbcSqliteDriver(
        url = "jdbc:sqlite:$DATABASE_NAME",
        properties = Properties(),
        schema = schemaSync
    )
}