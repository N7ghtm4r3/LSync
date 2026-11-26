package com.tecknobit.lsync.integration

import io.github.vinceglb.filekit.PlatformFile
import androidx.test.platform.app.InstrumentationRegistry
import java.nio.file.Files

internal actual suspend fun createSyncFoldersFixture(
    sourceFiles: Map<String, ByteArray>,
    destinationFiles: Map<String, ByteArray>,
): SyncFoldersFixture {
    val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir.toPath()
    val root = Files.createTempDirectory(cache, "lsync-fixture-").toFile()
    fun prepare(name: String, files: Map<String, ByteArray>): PlatformFile {
        val folder = root.resolve(name)
        check(folder.mkdirs())
        files.forEach { (path, bytes) ->
            val file = folder.resolve(path)
            requireNotNull(file.parentFile).mkdirs()
            file.writeBytes(bytes)
        }
        return PlatformFile(folder)
    }
    return try {
        val source = prepare("source", sourceFiles)
        val destination = prepare("destination", destinationFiles)
        object : SyncFoldersFixture {
            override val source = source
            override val destination = destination
            override suspend fun close() {
                check(root.deleteRecursively())
            }
        }
    } catch (failure: Throwable) {
        root.deleteRecursively()
        throw failure
    }
}
