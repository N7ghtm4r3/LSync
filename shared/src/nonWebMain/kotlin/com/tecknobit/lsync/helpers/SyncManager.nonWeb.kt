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
) = handleSync(
    source = source,
    destination = destination,
    destinationParent = destination.parent(),
    overwrite = overwrite,
    onDirectoryProcessed = onDirectoryProcessed,
    onFileAdded = onFileAdded,
    onFileSkipped = onFileSkipped,
    onFileOverwritten = onFileOverwritten
)

/**
 * Method used to synchronize an entry while retaining its known destination parent
 *
 * Conflicting entries remain in place. Alternate destinations are derived within [destinationParent],
 * and recursive calls retain the resolved destination directory as the parent of its children
 *
 * @param source The source entry to synchronize recursively
 * @param destination The destination entry receiving the synchronized content
 * @param destinationParent The known destination container, required to resolve file/directory conflicts
 * @param overwrite Whether existing destination files may be replaced
 * @param onDirectoryProcessed The optional callback marking processed directories and preserved entries
 * @param onFileAdded The optional callback invoked after a file is added to the destination
 * @param onFileSkipped The callback reporting a skipped file at its resolved destination path
 * @param onFileOverwritten The optional callback invoked after a destination file is overwritten
 *
 * @throws IllegalArgumentException If a file/directory conflict requires an unavailable destination parent
 */
private suspend fun handleSync(
    source: PlatformFile,
    destination: PlatformFile,
    destinationParent: PlatformFile?,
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

            destinationTarget = destination.asUniqueNamedFile(
                parent = destinationParent
            )
        }

        destinationTarget.createDirectories()
        onDirectoryProcessed?.invoke(destinationTarget)

        val sourceFolderFiles = source.list()
        sourceFolderFiles.forEach { file ->
            handleSync(
                source = file,
                destination = destinationTarget / file.name,
                destinationParent = destinationTarget,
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
                        destinationParent = destinationParent,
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

                if(destination.isDirectory()) {
                    destinationTarget = destination.asUniqueNamedFile(
                        parent = destinationParent
                    )
                }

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
 * @param destinationParent The known destination container required for the alternate copy
 * @param onFileCopied The callback invoked after a successful copy with whether the alternate path existed
 *     before copying and the derived destination entry
 *
 * @throws IllegalArgumentException If the destination parent is unavailable
 */
internal suspend fun PlatformFile.copyWithUniqueName(
    destination: PlatformFile,
    destinationParent: PlatformFile?,
    onFileCopied: ((Boolean, PlatformFile) -> Unit),
) {
    val uniqueNameFile = destination.asUniqueNamedFile(
        parent = destinationParent
    )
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
 * @param parent The known destination container required for the alternate path
 *
 * @return the derived destination entry as [PlatformFile]
 *
 * @throws IllegalArgumentException If the destination parent is unavailable
 */
internal fun PlatformFile.asUniqueNamedFile(
    parent: PlatformFile?
): PlatformFile {
    val container = requireNotNull(parent) {
        "A destination parent is required to resolve a file/directory conflict"
    }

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
