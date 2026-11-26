package com.tecknobit.lsync.integration

import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlin.random.Random

internal class HistoryFixture(val folders: SyncFoldersFixture) {
    val prefix = "history" + Random.nextLong().toULong().toString(16)

    fun record(
        label: String,
        type: SyncType = SyncType.SOURCE,
        sourceName: String = "$prefix Source $label",
        destinationName: String = "$prefix Backup $label",
        stats: LSync.SyncStats = LSync.SyncStats(duration = 120, size = 4096, ignoredFiles = 2),
        diff: LSync.SyncDiff = LSync.SyncDiff(addedFiles = 3, removedFiles = 1, overwrittenFile = 2),
    ) = LSync(
        sourceDevice = LSync.SyncDevice(
            deviceId = "$prefix-source-$label",
            deviceName = sourceName,
            folder = folders.source.path,
            type = DeviceType.DESKTOP,
        ),
        destinationDevice = LSync.SyncDevice(
            deviceId = "$prefix-destination-$label",
            deviceName = destinationName,
            folder = folders.destination.path,
            type = DeviceType.ANDROID,
        ),
        type = type,
        stats = stats,
        diff = diff,
    )
}

internal suspend fun withHistoryFixture(verify: suspend (HistoryFixture) -> Unit) {
    val bytes = "Saved synchronization fixture\n".encodeToByteArray()
    val folders = createSyncFoldersFixture(
        sourceFiles = mapOf("report.txt" to bytes),
        destinationFiles = mapOf("report.txt" to bytes),
    )
    try {
        DatabaseManager.createDatabase()
        verify(HistoryFixture(folders))
    } finally {
        withContext(NonCancellable) {
            folders.close()
        }
    }
}
