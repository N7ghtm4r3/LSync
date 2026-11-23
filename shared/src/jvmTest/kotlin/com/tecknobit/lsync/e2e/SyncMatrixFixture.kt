package com.tecknobit.lsync.e2e

import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import java.sql.Connection
import java.sql.DriverManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Owns synthetic folders and preference setup; the packaged app performs the synchronization. */
internal class SyncMatrixFixture(private val case: SyncMatrixCase) : AutoCloseable {
    private val device = matrixDevice()
    private val root = Files.createTempDirectory("lsync-matrix-").toFile().canonicalFile
    val source = root.resolve("${root.name}-source")
    val destination = root.resolve("${root.name}-destination")
    val selectedSource = device.selectedFolder(source)
    val selectedDestination = device.selectedFolder(destination)
    val sourcePath = device.selectedPath(selectedSource)
    val destinationPath = device.selectedPath(selectedDestination)

    init {
        try {
            prepare(source, case.source)
            prepare(destination, case.destination)
            assertTree(source, case.source)
            assertTree(destination, case.destination)
            device.selectPreferences(case.overwrite, case.deleteStale)
        } catch (failure: Throwable) {
            runCatching { close() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }

    private fun prepare(folder: File, tree: SyncTree) {
        check(folder.mkdirs())
        tree.directories.forEach { check(folder.resolve(it).mkdirs()) }
        tree.files.forEach { (path, content) ->
            val file = folder.resolve(path)
            file.parentFile.mkdirs()
            file.writeBytes(case.contents.getValue(content))
            if (case.sameModifiedTime) {
                check(file.setLastModified(1_700_000_000_000L))
                assertEquals(1_700_000_000_000L, file.lastModified())
            }
        }
    }

    fun assertFiles() {
        device.refreshFolder(selectedSource)
        device.refreshFolder(selectedDestination)
        assertTree(selectedSource, case.source)
        assertTree(selectedDestination, case.expected)
    }

    fun completeStaging() {
        device.completeStaging(source, selectedSource)
        device.completeStaging(destination, selectedDestination)
        // Mobile picker staging copies bytes; establish the requested timestamps on those copies.
        if (case.sameModifiedTime) {
            listOf(selectedSource to case.source, selectedDestination to case.destination).forEach { (folder, tree) ->
                tree.files.keys.forEach { path ->
                    device.setModifiedTime(folder, path, 1_700_000_000_000L)
                }
            }
        }
        device.refreshFolder(selectedSource)
        device.refreshFolder(selectedDestination)
        assertTree(selectedSource, case.source)
        assertTree(selectedDestination, case.destination)
    }

    private fun assertTree(folder: File, expected: SyncTree) {
        assertTrue(folder.isDirectory, "The selected ${folder.name} folder must remain present")
        // A conflict expectation names one generated sibling, without reproducing the hash algorithm.
        fun resolve(path: String): String = path.split('/').fold(folder) { parent, name ->
            if (name.endsWith("-*")) {
                val matches = parent.listFiles().orEmpty().filter { it.name.startsWith(name.dropLast(1)) }
                assertEquals(1, matches.size, "Exactly one conflict sibling: $path")
                matches.single()
            } else parent.resolve(name)
        }.relativeTo(folder).invariantSeparatorsPath

        val expectedFiles = expected.files.mapKeys { resolve(it.key) }
        val expectedDirectories = expected.directories.map(::resolve).toMutableSet()
        (expectedFiles.keys + expectedDirectories.toList()).forEach { path ->
            var parent = File(path).parentFile
            while (parent != null) {
                expectedDirectories.add(parent.invariantSeparatorsPath)
                parent = parent.parentFile
            }
        }
        val entries = folder.walkTopDown().drop(1).toList()
        assertEquals(expectedDirectories, entries.filter { it.isDirectory }.map { it.relativeTo(folder).invariantSeparatorsPath }.toSet(), "${folder.name}: directories")
        assertEquals(expectedFiles.keys, entries.filter { it.isFile }.map { it.relativeTo(folder).invariantSeparatorsPath }.toSet(), "${folder.name}: files")
        expectedFiles.forEach { (path, content) ->
            val bytes = case.contents.getValue(content)
            val actual = folder.resolve(path).readBytes()
            assertEquals(bytes.size, actual.size, "${folder.name}/$path: byte count")
            assertEquals(bytes.digest(), actual.digest(), "${folder.name}/$path: SHA-256")
        }
    }

    /** Checks the result written by the app; returns its visible history-card label. */
    suspend fun assertSavedResult(): String = withTimeout(10_000L) {
        var label = readSavedResult()
        while (label == null) {
            delay(100L)
            label = readSavedResult()
        }
        label
    }

    private fun readSavedResult(): String? = database { connection ->
        connection.prepareStatement("""
            SELECT sync.type, destination.name, stats.size, stats.ignoredFiles,
                   diff.addedFiles, diff.removedFiles, diff.overwrittenFile
            FROM Synchronization sync
            JOIN SyncDevice source ON source.id = sync.sourceDevice
            JOIN SyncDevice destination ON destination.id = sync.destinationDevice
            JOIN SyncStats stats ON stats.id = sync.stats
            JOIN SyncDiff diff ON diff.id = sync.diff
            WHERE source.folder = ? AND destination.folder = ?
        """.trimIndent()).use { query ->
            query.setString(1, sourcePath)
            query.setString(2, destinationPath)
            query.executeQuery().use resultSet@{ result ->
                if (!result.next()) return@resultSet null
                assertEquals("INTERNAL", result.getString("type"))
                assertEquals(case.source.files.values.sumOf { case.contents.getValue(it).size.toLong() }, result.getLong("size"))
                assertEquals(case.counts.getValue("ignored"), result.getInt("ignoredFiles"))
                assertEquals(case.counts.getValue("added"), result.getInt("addedFiles"))
                assertEquals(case.counts.getValue("removed"), result.getInt("removedFiles"))
                assertEquals(case.counts.getValue("overwritten"), result.getInt("overwrittenFile"))
                val label = result.getString("name")
                assertTrue(!result.next(), "One history record per matrix invocation")
                label
            }
        }
    }

    override fun close() {
        try {
            device.withDatabase(write = true) { file ->
                if (file.exists()) DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}").use(::cleanHistory)
            }
        } finally {
            try {
                device.close()
            } finally {
                check(root.deleteRecursively()) { "Could not clean matrix folders" }
            }
        }
    }

    private fun cleanHistory(connection: Connection) {
        connection.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
        connection.autoCommit = false
        try {
            val ids = connection.prepareStatement("SELECT DISTINCT syncId FROM SyncDevice WHERE folder = ? OR folder = ?").use { query ->
                query.setString(1, sourcePath)
                query.setString(2, destinationPath)
                query.executeQuery().use { result -> buildList { while (result.next()) add(result.getString(1)) } }
            }
            ids.forEach { id ->
                // Break the schema's circular links, then cascade only this fixture's records.
                listOf(
                    "UPDATE Synchronization SET sourceDevice = NULL, destinationDevice = NULL, stats = NULL, diff = NULL WHERE id = ?",
                    "DELETE FROM Synchronization WHERE id = ?",
                ).forEach { sql -> connection.prepareStatement(sql).use { it.setString(1, id); it.executeUpdate() } }
            }
            connection.commit()
        } catch (failure: Throwable) {
            connection.rollback()
            throw failure
        }
    }

    private fun <T> database(block: (Connection) -> T): T = device.withDatabase { file ->
        check(file.exists()) { "The relaunched app has not created its database" }
        DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}").use(block)
    }

    private fun ByteArray.digest() = MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { "%02x".format(it) }
}
