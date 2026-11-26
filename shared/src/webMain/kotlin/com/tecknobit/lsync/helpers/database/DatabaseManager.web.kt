@file:OptIn(ExperimentalWasmJsInterop::class)

package com.tecknobit.lsync.helpers.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.worker.createDefaultWebWorkerDriver

/**
 * The `DatabaseDriverProvider` class is useful to supply the web worker SQL driver for the application
 * database
 *
 * @author N7ghtm4r3 - Tecknobit
 */
@Suppress(names = ["EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING"])
internal actual class DatabaseDriverProvider actual constructor() {

    /**
     * Method used to obtain the web worker SQL database driver
     *
     * @param schema The application database schema contract
     *
     * @return the configured platform database driver as [SqlDriver]
     */
    actual suspend fun provideDriver(
        schema: SqlSchema<QueryResult.AsyncValue<Unit>>,
    ): SqlDriver {
        val webWorkerDriver = createDefaultWebWorkerDriver()

        return webWorkerDriver.also {
            schema.create(it).await()
        }
    }

}
