package com.tecknobit.lsync.helpers

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.tecknobit.LSyncDatabase

internal const val DATABASE_NAME = "lsync.db"

suspend fun createDatabase(): LSyncDatabase {
    val driver = provideDbDriver(
        schema = LSyncDatabase.Schema
    )

    return LSyncDatabase(
        driver = driver
    )
}

expect suspend fun provideDbDriver(
    schema: SqlSchema<QueryResult.AsyncValue<Unit>>
): SqlDriver