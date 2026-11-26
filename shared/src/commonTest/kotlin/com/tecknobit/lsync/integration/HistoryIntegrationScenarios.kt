package com.tecknobit.lsync.integration

import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.withContext
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
abstract class HistoryIntegrationScenarios {

    protected fun searchHistoryByEitherDeviceAndFilterByType() = runTest(timeout = 30.seconds) {
        withHistoryFixture { fixture ->
            val laptop = "${fixture.prefix} Laptop"
            val records = listOf(
                fixture.record("source", sourceName = laptop),
                fixture.record("destination", destinationName = laptop),
                fixture.record("other"),
                fixture.record("excludedType", type = SyncType.DESTINATION, sourceName = laptop),
            )
            records.forEach { LSyncRepository.saveSync(it) }

            val all = LSyncRepository.retrieveLSyncHistory(query = laptop, timeRange = TimeRange.TODAY)
            assertEquals(3, all.data.size)
            assertTrue(all.isLastPage)
            assertEquals(
                records.filter { it.sourceDevice.deviceName == laptop || it.destinationDevice.deviceName == laptop }
                    .map { it.sourceDevice.deviceName to it.destinationDevice.deviceName }.toSet(),
                all.data.map { it.sourceDevice.deviceName to it.destinationDevice.deviceName }.toSet(),
            )

            val source = LSyncRepository.retrieveLSyncHistory(
                query = laptop, type = SyncType.SOURCE, timeRange = TimeRange.ALL,
            )
            assertEquals(2, source.data.size)
            assertTrue(source.data.all { it.type == SyncType.SOURCE })
            assertEquals(
                records.take(2).map { it.sourceDevice.deviceName to it.destinationDevice.deviceName }.toSet(),
                source.data.map { it.sourceDevice.deviceName to it.destinationDevice.deviceName }.toSet(),
            )
            val destination = LSyncRepository.retrieveLSyncHistory(
                query = laptop, type = SyncType.DESTINATION, timeRange = TimeRange.ALL,
            )
            assertEquals(1, destination.data.size)
            assertEquals(SyncType.DESTINATION, destination.data.single().type)
            assertEquals(records.last().destinationDevice.deviceName, destination.data.single().destinationDevice.deviceName)

            val missing = LSyncRepository.retrieveLSyncHistory(query = "${fixture.prefix} Missing")
            assertTrue(missing.data.isEmpty())
            assertTrue(missing.isLastPage)
            assertEquals(4, LSyncRepository.retrieveLSyncHistory(query = fixture.prefix).data.size)
        }
    }
    protected fun browseHistoryPagesWithoutDuplicatesOrMissingRecords() = runTest(timeout = 30.seconds) {
        withHistoryFixture { fixture ->
            val pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE
            val records = (0 until pageSize * 2 + 3).map { index ->
                fixture.record(
                    label = index.toString(),
                    type = if (index % 2 == 0) SyncType.SOURCE else SyncType.DESTINATION,
                )
            }
            records.forEach { LSyncRepository.saveSync(it) }
            LSyncRepository.saveSync(fixture.record(
                "excluded", sourceName = "Unrelated laptop", destinationName = "Unrelated backup",
            ))

            val pages = (0..2).map { page ->
                LSyncRepository.retrieveLSyncHistory(page = page, query = fixture.prefix)
            }
            pages.forEachIndexed { index, response ->
                assertEquals(index, response.page)
                assertEquals(pageSize, response.pageSize)
                assertEquals(if (index < 2) pageSize else 3, response.dataSize)
                assertEquals(index + 1, response.nextPage)
                assertEquals(index == 2, response.isLastPage)
            }
            val all = pages.flatMap { it.data }
            assertEquals(records.size, all.size)
            assertEquals(all.size, all.map { it.id }.toSet().size, "Pages must not repeat synchronization IDs")
            assertEquals(
                records.map { it.sourceDevice.deviceName }.toSet(),
                all.map { it.sourceDevice.deviceName }.toSet(),
            )
            assertTrue(all.zipWithNext().all { (left, right) -> left.timestamp >= right.timestamp })
            val beyondLast = LSyncRepository.retrieveLSyncHistory(page = 3, query = fixture.prefix)
            assertTrue(beyondLast.data.isEmpty())
            assertTrue(beyondLast.isLastPage)

            val firstSourcePage = LSyncRepository.retrieveLSyncHistory(
                query = fixture.prefix, type = SyncType.SOURCE,
            )
            val lastSourcePage = LSyncRepository.retrieveLSyncHistory(
                page = firstSourcePage.nextPage, query = fixture.prefix, type = SyncType.SOURCE,
            )
            assertTrue(!firstSourcePage.isLastPage)
            assertTrue(lastSourcePage.isLastPage)
            assertEquals(pageSize, firstSourcePage.dataSize)
            assertEquals(2, lastSourcePage.dataSize)
            val sourceRecords = firstSourcePage.data + lastSourcePage.data
            assertTrue(sourceRecords.all { it.type == SyncType.SOURCE })
            assertEquals(
                records.filter { it.type == SyncType.SOURCE }.map { it.sourceDevice.deviceName }.toSet(),
                sourceRecords.map { it.sourceDevice.deviceName }.toSet(),
            )
            assertEquals(sourceRecords.size, sourceRecords.map { it.id }.toSet().size)
        }
    }

    protected fun filterAndPaginateInternalHistoryWithMatchingDeviceNames() = runTest(timeout = 30.seconds) {
        withHistoryFixture { fixture ->
            val localName = "${fixture.prefix} Local device"
            val pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE
            val records = (0 until pageSize + 2).map { index ->
                fixture.record(
                    label = "internal$index", type = SyncType.INTERNAL,
                    sourceName = localName, destinationName = localName,
                    stats = LSync.SyncStats(duration = index.toLong(), size = 4096, ignoredFiles = 1),
                )
            }
            records.forEach { LSyncRepository.saveSync(it) }
            listOf(SyncType.SOURCE, SyncType.DESTINATION).forEach { type ->
                LSyncRepository.saveSync(fixture.record(
                    "excluded$type", type = type, sourceName = localName, destinationName = localName,
                ))
            }
            val all = (0..1).flatMap { page ->
                LSyncRepository.retrieveLSyncHistory(page = page, query = localName).data
            }
            assertEquals(records.size + 2, all.size)
            assertEquals(setOf(SyncType.SOURCE, SyncType.DESTINATION, SyncType.INTERNAL), all.map { it.type }.toSet())

            val pages = (0..1).map { page ->
                LSyncRepository.retrieveLSyncHistory(
                    page = page, query = localName, type = SyncType.INTERNAL, timeRange = TimeRange.TODAY,
                )
            }
            assertEquals(pageSize, pages.first().dataSize)
            assertTrue(!pages.first().isLastPage)
            assertEquals(2, pages.last().dataSize)
            assertTrue(pages.last().isLastPage)
            val internal = pages.flatMap { it.data }
            assertEquals(records.size, internal.size)
            assertEquals(internal.size, internal.map { it.id }.toSet().size)
            assertTrue(internal.all { it.type == SyncType.INTERNAL })
            val details = internal.map { LSyncRepository.retrieveLSync(it.id) }
            assertEquals(records.map { it.stats.duration }.toSet(), details.map { it.stats.duration }.toSet())
            details.forEach { saved ->
                assertEquals(SyncType.INTERNAL, saved.type)
                assertEquals(localName, saved.sourceDevice.deviceName)
                assertEquals(localName, saved.destinationDevice.deviceName)
                assertEquals(records.first().sourceDevice.folder, saved.sourceDevice.folder)
                assertEquals(records.first().destinationDevice.folder, saved.destinationDevice.folder)
                assertEquals(records.first().stats.size, saved.stats.size)
                assertEquals(records.first().diff, saved.diff)
            }
            val missing = LSyncRepository.retrieveLSyncHistory(query = "${fixture.prefix} Missing", type = SyncType.INTERNAL)
            assertTrue(missing.data.isEmpty())
            val beyondLast = LSyncRepository.retrieveLSyncHistory(page = 2, query = localName, type = SyncType.INTERNAL)
            assertTrue(beyondLast.data.isEmpty())
            assertTrue(beyondLast.isLastPage)
        }
    }

    protected fun selectHistoryAndReadItsPersistedDetails() = runTest(timeout = 30.seconds) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val home = HomeScreenViewModel()
        try {
            withHistoryFixture { fixture ->
                val expected = listOf(
                    fixture.record(
                        "first",
                        stats = LSync.SyncStats(duration = 1500, size = 8192, ignoredFiles = 4),
                        diff = LSync.SyncDiff(addedFiles = 2, removedFiles = 3, overwrittenFile = 5),
                    ),
                    fixture.record(
                        "second", type = SyncType.DESTINATION,
                        stats = LSync.SyncStats(duration = 900, size = 2048, ignoredFiles = 1),
                        diff = LSync.SyncDiff(addedFiles = 7, removedFiles = 0, overwrittenFile = 2),
                    ),
                )
                val beforeSave = TimeFormatter.currentTimestamp()
                expected.forEach { LSyncRepository.saveSync(it) }
                val afterSave = TimeFormatter.currentTimestamp()
                val history = LSyncRepository.retrieveLSyncHistory(query = fixture.prefix)
                assertEquals(2, history.data.size)
                assertEquals(2, history.data.map { it.id }.toSet().size)
                assertEquals(null, home.selectedSyncId.value)

                expected.forEach { original ->
                    val summary = history.data.single { it.sourceDevice.deviceName == original.sourceDevice.deviceName }
                    home.selectSynchronization(summary.id)
                    assertEquals(summary.id, home.selectedSyncId.value)
                    val detail = LSyncRepository.retrieveLSync(requireNotNull(home.selectedSyncId.value))
                    assertEquals(summary.id, detail.id)
                    assertEquals(summary.timestamp, detail.timestamp)
                    assertTrue(detail.timestamp in beforeSave..afterSave)
                    assertEquals(original.type, detail.type)
                    assertEquals(original.stats, detail.stats)
                    assertEquals(original.diff, detail.diff)
                    assertEquals(original.sourceDevice.deviceName, detail.sourceDevice.deviceName)
                    assertEquals(original.sourceDevice.folder, detail.sourceDevice.folder)
                    assertEquals(original.sourceDevice.type, detail.sourceDevice.type)
                    assertEquals(original.destinationDevice.deviceName, detail.destinationDevice.deviceName)
                    assertEquals(original.destinationDevice.folder, detail.destinationDevice.folder)
                    assertEquals(original.destinationDevice.type, detail.destinationDevice.type)
                    assertEquals(summary.sourceDevice, detail.sourceDevice)
                    assertEquals(summary.destinationDevice, detail.destinationDevice)
                }
                home.selectSynchronization(null)
                assertEquals(null, home.selectedSyncId.value)
                assertEquals(
                    history.data.map { it.id }.toSet(),
                    LSyncRepository.retrieveLSyncHistory(query = fixture.prefix).data.map { it.id }.toSet(),
                )
            }
        } finally {
            withContext(NonCancellable) {
                try {
                    home.viewModelScope.coroutineContext[Job]?.cancelAndJoin()
                } finally {
                    Dispatchers.resetMain()
                }
            }
        }
    }

}
