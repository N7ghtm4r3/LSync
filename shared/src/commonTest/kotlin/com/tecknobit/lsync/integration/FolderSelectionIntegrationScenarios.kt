package com.tecknobit.lsync.integration

import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
abstract class FolderSelectionIntegrationScenarios {

    private val firstSource = mapOf("report.txt" to "Original report\n".encodeToByteArray())
    private val secondSource = mapOf(
        "projects/first/report.txt" to "Prima revisione — città\n".encodeToByteArray(),
        "projects/second/report.txt" to "Second revision\n".encodeToByteArray(),
        "projects/second/data/payload.bin" to byteArrayOf(0, 1, 127, -128, -1),
        "empty.txt" to byteArrayOf(),
    )
    private val firstDestination = mapOf("keep.txt" to "Existing first backup\n".encodeToByteArray())
    private val secondDestination = mapOf(
        "keep.txt" to "Existing second backup\n".encodeToByteArray(),
        "archive/keep.txt" to "Existing nested backup\n".encodeToByteArray(),
    )

    protected fun replaceSelectedSourceAndRecalculateItsContents() = runTest(timeout = 30.seconds) {
        withSelectionFixtures { first, second, dashboard ->
            assertEquals(null, dashboard.sourceTarget)
            assertEquals(null, dashboard.destinationTarget)
            dashboard.sourceTargetSelected(first.source)
            dashboard.destinationTargetSelected(first.destination)
            awaitSelection(dashboard)
            assertPendingContents(dashboard, firstSource)

            dashboard.sourceTargetSelected(second.source)
            awaitSelection(dashboard)

            assertEquals(second.source, dashboard.sourceTarget)
            assertEquals(first.destination, dashboard.destinationTarget)
            assertPendingContents(dashboard, secondSource)
        }
    }

    protected fun replaceSelectedDestinationAndKeepTheSourceContents() = runTest(timeout = 30.seconds) {
        withSelectionFixtures { first, second, dashboard ->
            dashboard.sourceTargetSelected(first.source)
            dashboard.destinationTargetSelected(first.destination)
            awaitSelection(dashboard)
            assertPendingContents(dashboard, firstSource)

            dashboard.destinationTargetSelected(second.destination)

            assertEquals(first.source, dashboard.sourceTarget)
            assertEquals(second.destination, dashboard.destinationTarget)
            assertPendingContents(dashboard, firstSource)
        }
    }

    private suspend fun TestScope.withSelectionFixtures(
        verify: suspend (SyncFoldersFixture, SyncFoldersFixture, DashboardScreenViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        var first: SyncFoldersFixture? = null
        var second: SyncFoldersFixture? = null
        var dashboard: DashboardScreenViewModel? = null
        try {
            val firstFolders = createSyncFoldersFixture(firstSource, firstDestination)
            first = firstFolders
            val secondFolders = createSyncFoldersFixture(secondSource, secondDestination)
            second = secondFolders
            assertFiles(firstFolders.source, firstSource)
            assertFiles(firstFolders.destination, firstDestination)
            assertFiles(secondFolders.source, secondSource)
            assertFiles(secondFolders.destination, secondDestination)
            val viewModel = DashboardScreenViewModel()
            dashboard = viewModel
            verify(firstFolders, secondFolders, viewModel)
            assertFiles(firstFolders.source, firstSource)
            assertFiles(firstFolders.destination, firstDestination)
            assertFiles(secondFolders.source, secondSource)
            assertFiles(secondFolders.destination, secondDestination)
        } finally {
            withContext(NonCancellable) {
                try {
                    dashboard?.viewModelScope?.coroutineContext?.get(Job)?.cancelAndJoin()
                } finally {
                    try {
                        second?.close()
                    } finally {
                        try {
                            first?.close()
                        } finally {
                            Dispatchers.resetMain()
                        }
                    }
                }
            }
        }
    }

    private suspend fun awaitSelection(dashboard: DashboardScreenViewModel) {
        val jobs = requireNotNull(dashboard.viewModelScope.coroutineContext[Job]).children.toList()
        withContext(Dispatchers.Default) {
            withTimeout(10.seconds) { jobs.joinAll() }
        }
    }

    private fun assertPendingContents(dashboard: DashboardScreenViewModel, files: Map<String, ByteArray>) {
        val state = dashboard.syncingState.value
        assertEquals(files.size.toLong(), state.totalFilesCount)
        assertEquals(files.values.sumOf { it.size.toLong() }, state.sizeAmount)
        assertEquals(SyncingStatus.PENDING, state.status)
        assertTrue(!state.isLoadingSyncingContent)
        assertTrue(!state.isSyncing)
        assertTrue(!state.isSyncingCompleted)
        assertEquals(0f, state.syncingProgress)
        assertEquals(0L, state.syncedFiles)
        assertEquals(0L, state.addedFiles)
        assertEquals(0L, state.removedFiles)
        assertEquals(0L, state.overwrittenFiles)
        assertEquals(0L, state.ignoredFiles)
        assertEquals(0L, state.startTimestamp)
        assertEquals(0L, state.endTimestamp)
    }

    private suspend fun assertFiles(root: PlatformFile, expected: Map<String, ByteArray>) {
        val actual = mutableMapOf<String, PlatformFile>()
        fun visit(directory: PlatformFile) {
            directory.list().forEach { file ->
                if (file.isDirectory()) visit(file)
                else actual[file.path.removePrefix(root.path.trimEnd('/') + "/")] = file
            }
        }
        visit(root)
        assertEquals(expected.keys, actual.keys, "Selection must preserve the folder contents")
        expected.forEach { (path, bytes) ->
            assertContentEquals(bytes, requireNotNull(actual[path]).readBytes(), path)
        }
    }
}
