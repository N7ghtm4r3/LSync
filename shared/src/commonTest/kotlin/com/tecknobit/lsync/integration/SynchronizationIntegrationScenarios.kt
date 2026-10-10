package com.tecknobit.lsync.integration

import androidx.lifecycle.viewModelScope
import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.dashboard.presentation.DashboardScreenViewModel
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.joinAll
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

            val history = LSyncRepository.retrieveLSyncHistory(timeRange = TimeRange.ALL)
            val records = history.data.filter {
                it.sourceDevice.folder == selected.source.path &&
                    it.destinationDevice.folder == selected.destination.path
            }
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
