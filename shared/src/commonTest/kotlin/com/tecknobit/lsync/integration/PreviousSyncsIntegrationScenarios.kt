package com.tecknobit.lsync.integration

import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.repositories.LSyncRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

abstract class PreviousSyncsIntegrationScenarios {

    protected fun retrieveHistoryOnlyForTheSelectedDevicePair() = runTest(timeout = 30.seconds) {
        withHistoryFixture { fixture ->
            val source = "${fixture.prefix} Laptop"
            val destination = "${fixture.prefix} Backup"
            fun record(label: String, duration: Long, sourceName: String = source, destinationName: String = destination) =
                fixture.record(
                    label = label,
                    type = if (duration == 10L) SyncType.SOURCE else SyncType.DESTINATION,
                    sourceName = sourceName,
                    destinationName = destinationName,
                    stats = LSync.SyncStats(duration = duration, size = 4096, ignoredFiles = 1),
                )
            val candidates = listOf(
                record("previousSource", 10),
                record("previousDestination", 20),
                record("sameSource", 40, destinationName = "${fixture.prefix} Other backup"),
                record("sameDestination", 50, sourceName = "${fixture.prefix} Other laptop"),
                record("reversed", 60, sourceName = destination, destinationName = source),
                record("selected", 30),
            )
            candidates.forEach { LSyncRepository.saveSync(it) }
            val fixtureHistory = LSyncRepository.retrieveLSyncHistory(query = fixture.prefix)
            assertEquals(6, fixtureHistory.data.size, "Prerequisites must include matching and excluded device pairs")
            val fixtureDetails = fixtureHistory.data.map { LSyncRepository.retrieveLSync(it.id) }
            val selected = fixtureDetails.single { it.stats.duration == 30L }
            val requiredIds = fixtureDetails.filter { it.stats.duration == 10L || it.stats.duration == 20L }
                .map { it.id }.toSet()
            val excludedIds = fixtureDetails.filter { it.stats.duration in setOf(40L, 50L, 60L) }
                .map { it.id }.toSet()
            assertEquals(2, requiredIds.size)
            assertEquals(3, excludedIds.size)

            val previous = LSyncRepository.retrievePreviousSyncs(lSync = selected, timeRange = TimeRange.ALL)
            val actualIds = previous.data.map { it.id }
            assertTrue(actualIds.containsAll(requiredIds), "Both source and destination synchronization records must be present")
            assertTrue(actualIds.none { it in excludedIds }, "Partial or reversed device pairs must not be present")
            assertEquals(actualIds.size, actualIds.toSet().size)
            assertTrue(previous.isLastPage)
            assertTrue(previous.data.all {
                it.sourceDevice.deviceName == source && it.destinationDevice.deviceName == destination
            })
            val details = previous.data.map { LSyncRepository.retrieveLSync(it.id) }
            assertTrue(details.all { it.stats.duration in setOf(10L, 20L, 30L) })
            assertEquals(
                setOf(SyncType.SOURCE, SyncType.DESTINATION),
                details.filter { it.id in requiredIds }.map { it.type }.toSet(),
            )
        }
    }

    protected fun filterAndPaginatePreviousSyncsForTheSelectedPair() = runTest(timeout = 30.seconds) {
        withHistoryFixture { fixture ->
            val source = "${fixture.prefix} Laptop"
            val destination = "${fixture.prefix} Backup"
            val pageSize = PaginatedResponse.DEFAULT_PAGE_SIZE
            val expectedDurations = (0 until pageSize + 2).map { 10L + it }.toSet()
            fun record(label: String, duration: Long, type: SyncType = SyncType.SOURCE,
                       sourceName: String = source, destinationName: String = destination) = fixture.record(
                label = label, type = type, sourceName = sourceName, destinationName = destinationName,
                stats = LSync.SyncStats(duration = duration, size = 4096, ignoredFiles = 1),
            )
            expectedDurations.forEach { LSyncRepository.saveSync(record("source$it", it)) }
            listOf(
                record("destination", 900, type = SyncType.DESTINATION),
                record("sameSource", 1000, destinationName = "${fixture.prefix} Other backup"),
                record("sameDestination", 1001, sourceName = "${fixture.prefix} Other laptop"),
                record("reversed", 1002, sourceName = destination, destinationName = source),
                record("selected", 777, type = SyncType.DESTINATION),
            ).forEach { LSyncRepository.saveSync(it) }

            val seededHistory = (0..1).flatMap { page ->
                LSyncRepository.retrieveLSyncHistory(page = page, query = fixture.prefix).data
            }
            assertEquals(expectedDurations.size + 5, seededHistory.size)
            val seededDetails = seededHistory.map { LSyncRepository.retrieveLSync(it.id) }
            val selected = seededDetails.single { it.stats.duration == 777L }
            val expectedIds = seededDetails.filter { it.stats.duration in expectedDurations }.map { it.id }.toSet()
            assertEquals(expectedDurations.size, expectedIds.size)

            val pages = (0..1).map { page ->
                LSyncRepository.retrievePreviousSyncs(
                    page = page, lSync = selected, query = source, type = SyncType.SOURCE, timeRange = TimeRange.ALL,
                )
            }
            pages.forEachIndexed { index, response ->
                assertEquals(index, response.page)
                assertEquals(pageSize, response.pageSize)
                assertEquals(if (index == 0) pageSize else 2, response.dataSize)
                assertEquals(index + 1, response.nextPage)
                assertEquals(index == 1, response.isLastPage)
            }
            val records = pages.flatMap { it.data }
            assertEquals(expectedIds, records.map { it.id }.toSet())
            assertEquals(records.size, records.map { it.id }.toSet().size, "Pages must not repeat synchronization IDs")
            assertTrue(records.all {
                it.type == SyncType.SOURCE && it.sourceDevice.deviceName == source &&
                    it.destinationDevice.deviceName == destination
            })
            assertEquals(expectedDurations, records.map { LSyncRepository.retrieveLSync(it.id).stats.duration }.toSet())
            assertTrue(records.zipWithNext().all { (left, right) -> left.timestamp >= right.timestamp })

            val byDestination = (0..1).flatMap { page ->
                LSyncRepository.retrievePreviousSyncs(
                    page = page, lSync = selected, query = destination, type = SyncType.SOURCE,
                ).data
            }
            assertEquals(expectedIds, byDestination.map { it.id }.toSet())
            assertEquals(expectedIds.size, byDestination.size)
            val missing = LSyncRepository.retrievePreviousSyncs(
                lSync = selected, query = "${fixture.prefix} Missing", type = SyncType.SOURCE,
            )
            assertTrue(missing.data.isEmpty())
            assertTrue(missing.isLastPage)
            val beyondLast = LSyncRepository.retrievePreviousSyncs(
                page = 2, lSync = selected, query = source, type = SyncType.SOURCE,
            )
            assertTrue(beyondLast.data.isEmpty())
            assertTrue(beyondLast.isLastPage)
        }
    }
    protected fun filterAndPaginatePreviousInternalSyncsWithMatchingDeviceNames() = runTest(timeout = 30.seconds) {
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
            listOf(
                fixture.record("source", type = SyncType.SOURCE, sourceName = localName, destinationName = localName),
                fixture.record("destination", type = SyncType.DESTINATION, sourceName = localName, destinationName = localName),
                fixture.record("other", type = SyncType.INTERNAL, sourceName = "${fixture.prefix} Other", destinationName = localName),
            ).forEach { LSyncRepository.saveSync(it) }
            val seeded = (0..1).flatMap { page ->
                LSyncRepository.retrieveLSyncHistory(page = page, query = fixture.prefix).data
            }
            assertEquals(records.size + 3, seeded.size)
            val expectedIds = seeded.filter {
                it.type == SyncType.INTERNAL && it.sourceDevice.deviceName == localName
            }.map { it.id }.toSet()
            assertEquals(records.size, expectedIds.size)
            val selected = LSyncRepository.retrieveLSync(expectedIds.first())
            val expectedPreviousIds = expectedIds - selected.id

            val pages = (0..1).map { page ->
                LSyncRepository.retrievePreviousSyncs(
                    page = page, lSync = selected, query = localName,
                    type = SyncType.INTERNAL, timeRange = TimeRange.TODAY,
                )
            }
            assertEquals(pageSize, pages.first().dataSize)
            assertTrue(!pages.first().isLastPage)
            assertEquals(1, pages.last().dataSize)
            assertTrue(pages.last().isLastPage)
            val previous = pages.flatMap { it.data }
            assertEquals(expectedPreviousIds, previous.map { it.id }.toSet())
            assertEquals(expectedPreviousIds.size, previous.size)
            assertTrue(previous.all {
                it.type == SyncType.INTERNAL && it.sourceDevice.deviceName == localName &&
                    it.destinationDevice.deviceName == localName
            })
            val beyondLast = LSyncRepository.retrievePreviousSyncs(
                page = 2, lSync = selected, query = localName, type = SyncType.INTERNAL,
            )
            assertTrue(beyondLast.data.isEmpty())
            assertTrue(beyondLast.isLastPage)
        }
    }
}
