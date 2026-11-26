package com.tecknobit.lsync.integration

import androidx.lifecycle.viewModelScope
import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.models.CurrentDeviceInfo
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingState
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
abstract class SynchronizationIntegrationScenarios {

    protected fun firstSynchronizationCopiesRealFilesAndPersistsItsResult() = runTest(timeout = 30.seconds) {
        withSyncPreferences {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val expectedFiles = mapOf(
                "notes.txt" to "Meeting notes — prima sincronizzazione\n".encodeToByteArray(),
                "documents/config.json" to "{\"project\":\"LSync\",\"enabled\":true}\n".encodeToByteArray(),
                "documents/payload.bin" to byteArrayOf(0, 1, 2, 127, -128, -1, 0),
                "empty.txt" to byteArrayOf(),
            )
            var folders: SyncFoldersFixture? = null
            var viewModel: DashboardScreenViewModel? = null

            try {
                val selected = createSyncFoldersFixture(
                    sourceFiles = expectedFiles,
                    destinationFiles = mapOf("obsolete.txt" to "Old destination content".encodeToByteArray()),
                )
                folders = selected
                assertFiles(selected.source, expectedFiles, "Fixture source")
                assertFiles(
                    selected.destination,
                    mapOf("obsolete.txt" to "Old destination content".encodeToByteArray()),
                    "Fixture destination",
                )
                DatabaseManager.createDatabase()
                val dashboard = DashboardScreenViewModel()
                viewModel = dashboard

                dashboard.sourceTargetSelected(selected.source)
                dashboard.destinationTargetSelected(selected.destination)
                awaitWork(dashboard)

                val expectedSize = expectedFiles.values.sumOf { it.size.toLong() }
                assertEquals(selected.source, dashboard.sourceTarget)
                assertEquals(selected.destination, dashboard.destinationTarget)
                assertEquals(4L, dashboard.syncingState.value.totalFilesCount)
                assertEquals(expectedSize, dashboard.syncingState.value.sizeAmount)
                assertEquals(SyncingStatus.PENDING, dashboard.syncingState.value.status)
                assertTrue(!dashboard.syncingState.value.isLoadingSyncingContent)

                dashboard.startSync(selected.source, selected.destination)
                awaitWork(dashboard)

                assertFiles(selected.destination, expectedFiles, "Synchronized destination")
                assertFiles(selected.source, expectedFiles, "Unmodified source")
                val result = dashboard.syncingState.value
                assertEquals(SyncingStatus.SUCCESS, result.status)
                assertTrue(result.isSyncingCompleted)
                assertTrue(!result.isSyncing)
                assertEquals(4L, result.syncedFiles)
                assertEquals(4L, result.addedFiles)
                assertEquals(1L, result.removedFiles)
                assertEquals(0L, result.overwrittenFiles)
                assertEquals(0L, result.ignoredFiles)

                val records = retrieveFixtureHistory(selected)
                assertEquals(1, records.size, "Exactly one history record must describe this synchronization")
                val saved = LSyncRepository.retrieveLSync(records.single().id)
                assertEquals(selected.source.path, saved.sourceDevice.folder)
                assertEquals(selected.destination.path, saved.destinationDevice.folder)
                assertEquals(expectedSize, saved.stats.size)
                assertEquals(0L, saved.stats.ignoredFiles)
                assertEquals(4L, saved.diff.addedFiles)
                assertEquals(1L, saved.diff.removedFiles)
                assertEquals(0L, saved.diff.overwrittenFile)
                assertEquals(result.syncDurationMillis, saved.stats.duration)
                assertLocalDeviceMetadata(saved)
            } finally {
                withContext(NonCancellable) {
                    viewModel?.viewModelScope?.coroutineContext?.get(Job)?.cancelAndJoin()
                    try {
                        folders?.close()
                    } finally {
                        Dispatchers.resetMain()
                    }
                }
            }
        }
    }

    protected fun synchronizeMixedDestinationAndPersistItsDiff() = runTest(timeout = 30.seconds) {
        val unchangedBytes = byteArrayOf(0, 1, -128, -1)
        val sourceFiles = mapOf(
            "reports/current.txt" to "Revision two\n".encodeToByteArray(),
            "reports/stable.bin" to unchangedBytes,
            "reports/new.txt" to "New report\n".encodeToByteArray(),
            "empty.txt" to byteArrayOf(),
        )
        val destinationFiles = mapOf(
            "reports/current.txt" to "Revision one\n".encodeToByteArray(),
            "reports/stable.bin" to unchangedBytes,
            "empty.txt" to byteArrayOf(),
            "obsolete.txt" to "Old root report\n".encodeToByteArray(),
            "archive/obsolete.txt" to "Old nested report\n".encodeToByteArray(),
        )
        withSyncFixture(sourceFiles, destinationFiles) { folders, dashboard ->
            dashboard.startSync(folders.source, folders.destination)
            awaitWork(dashboard)

            assertFiles(folders.destination, sourceFiles, "Updated destination")
            assertFiles(folders.source, sourceFiles, "Unmodified source")
            assertTrue(folders.destination.list().none { it.name == "archive" }, "The obsolete directory must be removed")
            // Overwrite replaces all three existing files, including identical content.
            // Deletion counts obsolete.txt, archive and archive/obsolete.txt.
            assertCompletedSync(dashboard.syncingState.value, added = 1, removed = 3, overwritten = 3, ignored = 0)
            val records = retrieveFixtureHistory(folders)
            assertEquals(1, records.size, "One history record must describe the mixed synchronization")
            assertSavedResult(records.single().id, folders, dashboard.syncingState.value)
        }
    }

    protected fun repeatAlignedSynchronizationWithoutAccumulatingCounters() = runTest(timeout = 30.seconds) {
        val files = mapOf(
            "reports/unchanged.txt" to "Already synchronized\n".encodeToByteArray(),
            "payload.bin" to byteArrayOf(0, 1, 127, -128, -1),
            "empty.txt" to byteArrayOf(),
        )
        withSyncFixture(files, files) { folders, dashboard ->
            dashboard.startSync(folders.source, folders.destination)
            awaitWork(dashboard)

            assertFiles(folders.destination, files, "Already aligned destination")
            assertFiles(folders.source, files, "Unmodified source")
            val firstResult = dashboard.syncingState.value
            assertCompletedSync(firstResult, added = 0, removed = 0, overwritten = 3, ignored = 0)
            val firstRecords = retrieveFixtureHistory(folders)
            assertEquals(1, firstRecords.size, "One record must describe the first aligned synchronization")
            val firstId = firstRecords.single().id
            assertSavedResult(firstId, folders, firstResult)

            dashboard.retry()

            val pending = dashboard.syncingState.value
            assertEquals(SyncingStatus.PENDING, pending.status)
            assertTrue(!pending.isSyncingCompleted)
            assertTrue(!pending.isSyncing)
            assertTrue(!pending.isLoadingSyncingContent)
            assertEquals(0f, pending.syncingProgress)
            assertEquals(0L, pending.syncedFiles)
            assertEquals(0L, pending.addedFiles)
            assertEquals(0L, pending.removedFiles)
            assertEquals(0L, pending.overwrittenFiles)
            assertEquals(0L, pending.ignoredFiles)
            assertEquals(-1L, pending.estimatedTime)
            assertEquals(0L, pending.startTimestamp)
            assertEquals(0L, pending.endTimestamp)
            assertEquals(firstResult.totalFilesCount, pending.totalFilesCount)
            assertEquals(firstResult.sizeAmount, pending.sizeAmount)
            assertEquals(folders.source, dashboard.sourceTarget)
            assertEquals(folders.destination, dashboard.destinationTarget)
            assertEquals(listOf(firstId), retrieveFixtureHistory(folders).map { it.id })
            assertFiles(folders.destination, files, "Destination after retry")

            dashboard.startSync(folders.source, folders.destination)
            awaitWork(dashboard)

            assertFiles(folders.destination, files, "Destination after repeated synchronization")
            assertFiles(folders.source, files, "Source after repeated synchronization")
            val secondResult = dashboard.syncingState.value
            assertCompletedSync(secondResult, added = 0, removed = 0, overwritten = 3, ignored = 0)
            val records = retrieveFixtureHistory(folders)
            assertEquals(2, records.size, "Each completed synchronization must have its own history record")
            assertEquals(2, records.map { it.id }.toSet().size)
            assertTrue(records.any { it.id == firstId }, "The first history record must remain available")
            val secondId = records.single { it.id != firstId }.id
            assertSavedResult(firstId, folders, firstResult)
            assertSavedResult(secondId, folders, secondResult)
        }
    }

    protected fun preserveChangedAndObsoleteFilesWithBothPreferencesDisabled() =
        synchronizeWithPreferences(overwrite = false, deleteStale = false)

    protected fun overwriteChangedFilesWithoutDeletingObsoleteFiles() =
        synchronizeWithPreferences(overwrite = true, deleteStale = false)

    protected fun deleteObsoleteFilesWithoutOverwritingChangedFiles() =
        synchronizeWithPreferences(overwrite = false, deleteStale = true)

    protected fun overwriteChangedFilesAndDeleteObsoleteFiles() =
        synchronizeWithPreferences(overwrite = true, deleteStale = true)

    private fun synchronizeWithPreferences(overwrite: Boolean, deleteStale: Boolean) = runTest(timeout = 30.seconds) {
        val sourceFiles = mapOf(
            "report.txt" to "Updated report\n".encodeToByteArray(),
            "stable.bin" to byteArrayOf(0, 127, -128, -1),
            "nested/new.txt" to "New report\n".encodeToByteArray(),
        )
        val destinationFiles = mapOf(
            "report.txt" to "Original report\n".encodeToByteArray(),
            "stable.bin" to sourceFiles.getValue("stable.bin"),
            "archive/obsolete.txt" to "Keep unless deletion is enabled\n".encodeToByteArray(),
        )
        val expected = destinationFiles.toMutableMap().apply {
            put("nested/new.txt", sourceFiles.getValue("nested/new.txt"))
            if (overwrite) put("report.txt", sourceFiles.getValue("report.txt"))
            if (deleteStale) remove("archive/obsolete.txt")
        }

        withSyncFixture(sourceFiles, destinationFiles, overwrite, deleteStale) { folders, dashboard ->
            dashboard.startSync(folders.source, folders.destination)
            awaitWork(dashboard)

            assertFiles(folders.destination, expected, "Destination respecting both preferences")
            assertFiles(folders.source, sourceFiles, "Unmodified source")
            assertEquals(!deleteStale, folders.destination.list().any { it.name == "archive" }, "Stale directory retention follows the deletion preference")
            val result = dashboard.syncingState.value
            assertCompletedSync(
                // Both report.txt and stable.bin are overwritten; archive and its file are removed.
                result, added = 1, removed = if (deleteStale) 2 else 0,
                overwritten = if (overwrite) 2 else 0, ignored = if (overwrite) 0 else 2,
            )
            val history = retrieveFixtureHistory(folders)
            assertEquals(1, history.size)
            assertSavedResult(history.single().id, folders, result)
        }
    }

    private suspend fun TestScope.withSyncFixture(
        sourceFiles: Map<String, ByteArray>,
        destinationFiles: Map<String, ByteArray>,
        overwrite: Boolean = true,
        deleteStale: Boolean = true,
        verify: suspend (SyncFoldersFixture, DashboardScreenViewModel) -> Unit,
    ) = withSyncPreferences(overwrite, deleteStale) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        var folders: SyncFoldersFixture? = null
        var viewModel: DashboardScreenViewModel? = null
        try {
            val selected = createSyncFoldersFixture(sourceFiles, destinationFiles)
            folders = selected
            assertFiles(selected.source, sourceFiles, "Fixture source")
            assertFiles(selected.destination, destinationFiles, "Fixture destination")
            DatabaseManager.createDatabase()
            val dashboard = DashboardScreenViewModel()
            viewModel = dashboard
            dashboard.sourceTargetSelected(selected.source)
            dashboard.destinationTargetSelected(selected.destination)
            awaitWork(dashboard)
            assertEquals(selected.source, dashboard.sourceTarget)
            assertEquals(selected.destination, dashboard.destinationTarget)
            assertEquals(sourceFiles.size.toLong(), dashboard.syncingState.value.totalFilesCount)
            assertEquals(sourceFiles.values.sumOf { it.size.toLong() }, dashboard.syncingState.value.sizeAmount)
            assertEquals(SyncingStatus.PENDING, dashboard.syncingState.value.status)
            assertTrue(!dashboard.syncingState.value.isLoadingSyncingContent)
            verify(selected, dashboard)
        } finally {
            withContext(NonCancellable) {
                viewModel?.viewModelScope?.coroutineContext?.get(Job)?.cancelAndJoin()
                try {
                    folders?.close()
                } finally {
                    Dispatchers.resetMain()
                }
            }
        }
    }

    private fun assertCompletedSync(
        result: SyncingState,
        added: Long,
        removed: Long,
        overwritten: Long,
        ignored: Long,
    ) {
        assertEquals(SyncingStatus.SUCCESS, result.status)
        assertTrue(result.isSyncingCompleted)
        assertTrue(!result.isSyncing)
        assertTrue(!result.isLoadingSyncingContent)
        assertEquals(1f, result.syncingProgress)
        assertEquals(added + overwritten + ignored, result.syncedFiles)
        assertEquals(added, result.addedFiles)
        assertEquals(removed, result.removedFiles)
        assertEquals(overwritten, result.overwrittenFiles)
        assertEquals(ignored, result.ignoredFiles)
    }

    private suspend fun retrieveFixtureHistory(folders: SyncFoldersFixture): List<LSyncHistoryRecord> {
        val records = mutableListOf<LSyncHistoryRecord>()
        var page = 0
        do {
            val history = LSyncRepository.retrieveLSyncHistory(page = page++, timeRange = TimeRange.ALL)
            records.addAll(history.data.filter {
                it.sourceDevice.folder == folders.source.path &&
                    it.destinationDevice.folder == folders.destination.path
            })
        } while (history.data.size == history.pageSize)
        return records
    }

    private suspend fun assertSavedResult(id: String, folders: SyncFoldersFixture, result: SyncingState) {
        val saved = LSyncRepository.retrieveLSync(id)
        assertEquals(id, saved.id)
        assertLocalDeviceMetadata(saved)
        assertEquals(folders.source.path, saved.sourceDevice.folder)
        assertEquals(folders.destination.path, saved.destinationDevice.folder)
        assertEquals(result.sizeAmount, saved.stats.size)
        assertEquals(result.syncDurationMillis, saved.stats.duration)
        assertEquals(result.ignoredFiles, saved.stats.ignoredFiles)
        assertEquals(result.addedFiles, saved.diff.addedFiles)
        assertEquals(result.removedFiles, saved.diff.removedFiles)
        assertEquals(result.overwrittenFiles, saved.diff.overwrittenFile)
    }

    private fun assertLocalDeviceMetadata(saved: LSync) {
        assertEquals(SyncType.INTERNAL, saved.type)
        listOf(saved.sourceDevice, saved.destinationDevice).forEach { device ->
            assertEquals(CurrentDeviceInfo.name, device.deviceName)
            assertEquals(CurrentDeviceInfo.deviceType, device.type)
        }
    }

    private suspend fun awaitWork(viewModel: DashboardScreenViewModel) {
        val jobs = requireNotNull(viewModel.viewModelScope.coroutineContext[Job]).children.toList()
        withContext(Dispatchers.Default) {
            withTimeout(10.seconds) {
                jobs.joinAll()
            }
        }
    }

    private suspend fun assertFiles(
        folder: PlatformFile,
        expected: Map<String, ByteArray>,
        description: String,
    ) {
        val files = collectFiles(folder)
        assertEquals(expected.keys, files.keys, "$description: relative paths")
        expected.forEach { (path, bytes) ->
            assertContentEquals(bytes, requireNotNull(files[path]).readBytes(), "$description: $path")
        }
    }

    private fun collectFiles(root: PlatformFile): Map<String, PlatformFile> {
        val files = mutableMapOf<String, PlatformFile>()
        fun visit(directory: PlatformFile) {
            directory.list().forEach { file ->
                if (file.isDirectory()) {
                    visit(file)
                } else {
                    files[file.path.removePrefix(root.path.trimEnd('/') + "/")] = file
                }
            }
        }
        visit(root)
        return files
    }
}
