package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile

internal actual suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean,
    onDirectoryProcessed: ((PlatformFile) -> Unit)?,
    onFileAdded: ((PlatformFile) -> Unit)?,
    onFileSkipped: (PlatformFile) -> Unit,
    onFileOverwritten: ((PlatformFile) -> Unit)?
) {
}

internal actual suspend fun handleStaleFileDeletion(
    file: PlatformFile
) {
}