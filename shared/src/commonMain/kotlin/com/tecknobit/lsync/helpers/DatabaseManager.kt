package com.tecknobit.lsync.helpers

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.tecknobit.LSyncDatabase

object DatabaseManager {

    internal const val DATABASE_NAME = "lsync.db"

    suspend fun createDatabase(): LSyncDatabase {
        val databaseDriverProvider = DatabaseDriverProvider()
        val driver = databaseDriverProvider.provideDriver(
            schema = LSyncDatabase.Schema
        )

        return LSyncDatabase(
            driver = driver
        )
    }

}

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect class DatabaseDriverProvider() {

    suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver

}