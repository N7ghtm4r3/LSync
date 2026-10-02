@file:OptIn(ExperimentalWasmJsInterop::class)

package com.tecknobit.lsync.helpers.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.worker.createDefaultWebWorkerDriver

@Suppress(names = ["EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING"])
internal actual class DatabaseDriverProvider actual constructor() {

    actual suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver {
        val webWorkerDriver = createDefaultWebWorkerDriver()

        return webWorkerDriver.also {
            schema.create(it).await()
        }
    }

}
