@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.tecknobit.lsync.integration

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.write
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

internal actual suspend fun createSyncFoldersFixture(
    sourceFiles: Map<String, ByteArray>,
    destinationFiles: Map<String, ByteArray>,
): SyncFoldersFixture {
    val path = NSTemporaryDirectory() + "lsync-fixture-" + NSUUID().UUIDString
    val root = PlatformFile(path)
    root.createDirectories()
    suspend fun prepare(name: String, files: Map<String, ByteArray>): PlatformFile {
        val folder = PlatformFile(root, name)
        folder.createDirectories()
        files.forEach { (relativePath, bytes) ->
            val parentPath = relativePath.substringBeforeLast('/', "")
            if (parentPath.isNotEmpty()) PlatformFile(folder, parentPath).createDirectories()
            PlatformFile(folder, relativePath).write(bytes)
        }
        return folder
    }
    return try {
        val source = prepare("source", sourceFiles)
        val destination = prepare("destination", destinationFiles)
        object : SyncFoldersFixture {
            override val source = source
            override val destination = destination
            override suspend fun close() {
                root.delete(recursively = true)
            }
        }
    } catch (failure: Throwable) {
        root.delete(recursively = true)
        throw failure
    }
}
