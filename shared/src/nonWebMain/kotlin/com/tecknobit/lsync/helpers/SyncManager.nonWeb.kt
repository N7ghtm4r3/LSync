package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.copyTo
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.name


internal actual suspend fun handleStaleFileDeletion(
    file: PlatformFile
) {
    file.delete(
        recursively = true
    )
}

internal actual suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean,
    onDirectoryProcessed: ((PlatformFile) -> Unit)?,
    onFileAdded: ((PlatformFile) -> Unit)?,
    onFileSkipped: (PlatformFile) -> Unit,
    onFileOverwritten: ((PlatformFile) -> Unit)?
) {
    if (sourceFolder.isDirectory()) {
        destinationFolder.createDirectories()
        onDirectoryProcessed?.invoke(destinationFolder)

        val sourceFolderFiles = sourceFolder.list()
        sourceFolderFiles.forEach { file ->
            handleSync(
                sourceFolder = file,
                destinationFolder = destinationFolder / file.name,
                overwrite = overwrite,
                onFileAdded = onFileAdded,
                onFileSkipped = onFileSkipped,
                onFileOverwritten = onFileOverwritten,
            )
        }
    } else {
        when {
            !destinationFolder.exists() -> {
                sourceFolder.copyTo(
                    destination = destinationFolder
                )

                onFileAdded?.invoke(destinationFolder)
            }
            overwrite -> {
                sourceFolder.copyTo(
                    destination = destinationFolder
                )

                onFileOverwritten?.invoke(destinationFolder)
            }
            else -> onFileSkipped.invoke(destinationFolder)
        }
    }
}