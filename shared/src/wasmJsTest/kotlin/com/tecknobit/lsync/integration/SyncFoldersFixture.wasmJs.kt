@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.tecknobit.lsync.integration

import io.github.vinceglb.filekit.BrowserFile
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.WebFile
import io.github.vinceglb.filekit.fromWebDirectoryFiles
import kotlin.io.encoding.Base64
import kotlin.random.Random

internal actual suspend fun createSyncFoldersFixture(
    sourceFiles: Map<String, ByteArray>,
    destinationFiles: Map<String, ByteArray>,
): SyncFoldersFixture {
    val id = Random.nextLong().toULong().toString(16)
    fun prepare(name: String, files: Map<String, ByteArray>): PlatformFile =
        requireNotNull(
            PlatformFile.fromWebDirectoryFiles(
                files.map { (path, bytes) ->
                    WebFile.FileWrapper(
                        file = browserFile(Base64.encode(bytes), path.substringAfterLast('/')),
                        path = "lsync-$id-$name/$path",
                    )
                },
            ),
        )
    val source = prepare("source", sourceFiles)
    val destination = prepare("destination", destinationFiles)
    return object : SyncFoldersFixture {
        override val source = source
        override val destination = destination
        override suspend fun close() = Unit
    }
}

private fun browserFile(base64: String, name: String): BrowserFile =
    js("new File([Uint8Array.from(atob(base64), c => c.charCodeAt(0))], name)")
