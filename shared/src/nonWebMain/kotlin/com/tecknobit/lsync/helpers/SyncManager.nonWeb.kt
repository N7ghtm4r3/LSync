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

internal fun PlatformFile.asUniqueNamedFile(
    parent: PlatformFile?
): PlatformFile {
    val container = requireNotNull(parent) {
        "A destination parent is required to resolve a file/directory conflict"
    }

    return container / "${this.name}-${this.path.hashCode()}"
}

internal actual suspend fun handleStaleFileDeletion(
    file: PlatformFile
) {
    file.delete(
        mustExist = false,
        recursively = true
    )
}