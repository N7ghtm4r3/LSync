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
import io.github.vinceglb.filekit.parent
import io.github.vinceglb.filekit.path

/**
 * Method used to synchronize files and directories on native and desktop platforms
 *
 * Existing files are overwritten only when [overwrite] is enabled. Conflicting destination entries are
 * preserved, and content copied beside them uses a name derived from the destination path hash
 *
 * The known destination parent is retained during recursive traversal so alternate copies remain in
 * the correct destination container
 *
 * @param source The source entry to synchronize recursively
 * @param destination The destination entry receiving the synchronized content
 * @param overwrite Whether existing destination files may be replaced
 * @param onDirectoryProcessed The optional callback marking processed directories and preserved entries
 * @param onFileAdded The optional callback invoked after a file is added to the destination
 * @param onFileSkipped The callback reporting a skipped file at its resolved destination path
 * @param onFileOverwritten The optional callback invoked after a destination file is overwritten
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
    if (source.isDirectory()) {
        var destinationTarget = destination
        if(destinationTarget.exists() && !destinationTarget.isDirectory()) {
            destination.preserveAsOriginal {
                onDirectoryProcessed?.invoke(destination)
            }
            destinationTarget = destination.asUniqueNamedFile()
        }

        destinationTarget.createDirectories()
        onDirectoryProcessed?.invoke(destinationTarget)

        val sourceFolderFiles = source.list()
        sourceFolderFiles.forEach { file ->
            handleSync(
                source = file,
                destination = destinationTarget / file.name,
                onDirectoryProcessed = onDirectoryProcessed,
                overwrite = overwrite,
                onFileAdded = onFileAdded,
                onFileSkipped = onFileSkipped,
                onFileOverwritten = onFileOverwritten,
            )
        }
    } else {
        when {
            !destination.exists() -> {
                source.copyTo(
                    destination = destination
                )

                onFileAdded?.invoke(destination)
            }
            overwrite -> {
                if(destination.isDirectory()) {
                    destination.preserveDirectoryAsOriginal { file ->
                        onDirectoryProcessed?.invoke(file)
                    }

                    source.copyWithUniqueName(
                        destination = destination,
                        onFileCopied = { isOverwritten, uniqueFile ->
                            if(isOverwritten)
                                onFileOverwritten?.invoke(uniqueFile)
                            else
                                onFileAdded?.invoke(uniqueFile)
                        }
                    )
                } else {
                    source.copyTo(
                        destination = destination
                    )

                    onFileOverwritten?.invoke(destination)
                }
            }
            else -> {
                var destinationTarget = destination
                destinationTarget.preserveDirectoryAsOriginal { file ->
                    onDirectoryProcessed?.invoke(file)
                }

                if(destination.isDirectory())
                    destinationTarget = destination.asUniqueNamedFile()

                onFileSkipped.invoke(destinationTarget)
            }
        }
    }
}

/**
 * Method used to copy a file to the alternate destination path produced by [asUniqueNamedFile]
 *
 * The alternate path is derived within the known destination parent
 *
 * @receiver The source file to copy
 * @param destination The destination entry from which the alternate copy path is derived
 * @param onFileCopied The callback invoked after a successful copy with whether the alternate path existed
 *     before copying and the derived destination entry
 *
 * @throws IllegalArgumentException If the destination parent is unavailable
 */
internal suspend fun PlatformFile.copyWithUniqueName(
    destination: PlatformFile,
    onFileCopied: ((Boolean, PlatformFile) -> Unit),
) {
    val uniqueNameFile = destination.asUniqueNamedFile()
    val overwritten = uniqueNameFile.exists()

    this.copyTo(
        destination = uniqueNameFile
    )

    onFileCopied(overwritten, uniqueNameFile)
}

/**
 * Method used to derive a repeatable alternate destination path for a conflicting entry
 *
 * The full entry name is suffixed with a hyphen and the hash of its path. The known destination parent
 * is required as the container. The resulting path is not checked for existence
 *
 * @receiver The destination entry whose name and path determine the alternate path
 *
 * @return the derived destination entry as [PlatformFile]
 *
 * @throws IllegalArgumentException If the destination parent is unavailable
 */
internal fun PlatformFile.asUniqueNamedFile(): PlatformFile {
    val container = this.parent() ?: this

    return container / "${this.name}-${this.path.hashCode()}"
}

/**
 * Method used to delete a stale destination file on native and desktop platforms
 *
 * @param file The destination entry to delete recursively
 */
internal actual suspend fun handleStaleFileDeletion(
    file: PlatformFile
) {
    file.delete(
        mustExist = false,
        recursively = true
    )
}