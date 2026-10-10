package com.tecknobit.lsync.integration

import io.github.vinceglb.filekit.PlatformFile

internal interface SyncFoldersFixture {
    val source: PlatformFile
    val destination: PlatformFile

    suspend fun close()
}

internal expect suspend fun createSyncFoldersFixture(
    sourceFiles: Map<String, ByteArray>,
    destinationFiles: Map<String, ByteArray>,
): SyncFoldersFixture
