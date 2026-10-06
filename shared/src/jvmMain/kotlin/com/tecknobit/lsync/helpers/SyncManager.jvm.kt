@file:OptIn(ExperimentalPathApi::class)

package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import kotlin.io.path.CopyActionResult
import kotlin.io.path.CopyActionResult.CONTINUE
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.copyTo
import kotlin.io.path.copyToRecursively
import kotlin.io.path.exists
import kotlin.io.path.isDirectory

internal actual suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean,
    removeStale: Boolean,
    onFileAdded: ((PlatformFile) -> Unit)?,
    onFileSkipped: (PlatformFile) -> Unit,
    onFileOverwritten: ((PlatformFile) -> Unit)?,
) {
    val sourceDirectoryPath = sourceFolder.file.toPath()
    val destinationDirectoryPath = destinationFolder.file.toPath()

    sourceDirectoryPath.copyToRecursively(
        target = destinationDirectoryPath,
        followLinks = false,
        copyAction = { source, destination ->
            if (source.isDirectory(NOFOLLOW_LINKS)) {
                return@copyToRecursively source.copyToIgnoringExistingDirectory(
                    target = destination,
                    followLinks = false
                )
            }

            val destinationFile = PlatformFile(
                file = destination.toFile()
            )

            if (source.contentEquals(destination)) {
                onFileSkipped(destinationFile)

                return@copyToRecursively CONTINUE
            }

            if (!destination.exists()) {
                source.copyAndContinue(
                    destination = destination,
                    onCopy = {
                        onFileAdded?.invoke(destinationFile)
                    }
                )
            } else {
                if (overwrite) {
                    source.copyAndContinue(
                        destination = destination,
                        onCopy = {
                            onFileOverwritten?.invoke(destinationFile)
                        }
                    )
                } else {
                    onFileSkipped(destinationFile)

                    CONTINUE
                }
            }
        }
    )
}

private fun Path.contentEquals(
    other: Path?
): Boolean {
    if (other == null || !other.exists())
        return false

    val sizeMismatch = Files.size(this) == Files.size(other)
    if (!sizeMismatch)
        return false

    val result = Files.mismatch(this, other)
    return result == -1L
}

private fun Path.copyAndContinue(
    destination: Path,
    onCopy: (() -> Unit)? = null
): CopyActionResult {
    this.copyTo(
        target = destination,
        NOFOLLOW_LINKS, REPLACE_EXISTING
    )

    onCopy?.invoke()

    return CONTINUE
}