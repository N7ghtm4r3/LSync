package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile

internal actual suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean,
    removeStale: Boolean,
    onFileAdded: ((PlatformFile) -> Unit)?,
    onFileRemoved: ((PlatformFile) -> Unit)?,
    onFileOverwritten: ((PlatformFile) -> Unit)?,
) {
}