package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile

/**
 * Method used to provide the web synchronization hook for the selected folders
 *
 * The current implementation performs no file operations and invokes no callbacks
 *
 * @param source The source entry supplied for synchronization
 * @param destination The destination entry supplied for synchronization
 * @param overwrite Whether existing destination files may be replaced
 * @param onDirectoryProcessed The optional callback for processed directories and preserved entries
 * @param onFileAdded The optional callback for a file added to the destination
 * @param onFileSkipped The callback for a destination file retained without copying
 * @param onFileOverwritten The optional callback for an overwritten destination file
 */
internal actual suspend fun handleSync(
    source: PlatformFile,
    destination: PlatformFile,
    overwrite: Boolean,
    onDirectoryProcessed: ((PlatformFile) -> Unit)?,
    onFileAdded: ((PlatformFile) -> Unit)?,
    onFileSkipped: (PlatformFile) -> Unit,
    onFileOverwritten: ((PlatformFile) -> Unit)?
) {
}

/**
 * Method used to provide the web deletion hook for a stale destination file
 *
 * @param file The destination file selected for removal
 */
internal actual suspend fun handleStaleFileDeletion(
    file: PlatformFile
) {
}