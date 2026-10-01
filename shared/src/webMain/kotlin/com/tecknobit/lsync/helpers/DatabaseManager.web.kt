@file:OptIn(ExperimentalWasmJsInterop::class)

package com.tecknobit.lsync.helpers

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.worker.createDefaultWebWorkerDriver

actual suspend fun provideDbDriver(
    schema: SqlSchema<QueryResult.AsyncValue<Unit>>
): SqlDriver {
    val webWorkerDriver = createDefaultWebWorkerDriver()

    return webWorkerDriver.also {
        schema.create(it).await()
    }
}