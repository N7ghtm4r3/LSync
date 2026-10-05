@file:OptIn(ExperimentalPathApi::class)

package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import java.nio.file.Path
import kotlin.io.path.CopyActionResult
import kotlin.io.path.CopyActionResult.CONTINUE
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.copyTo
import kotlin.io.path.copyToRecursively
import kotlin.io.path.exists

internal actual suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean,
    removeStale: Boolean,
    onFileAdded: ((PlatformFile) -> Unit)?,
    onFileRemoved: ((PlatformFile) -> Unit)?,
    onFileOverwritten: ((PlatformFile) -> Unit)?,
) {
    val sourceDirectoryPath = sourceFolder.file.toPath()
    val destinationDirectoryPath = destinationFolder.file.toPath()

    sourceDirectoryPath.copyToRecursively(
        target = destinationDirectoryPath,
        followLinks = false,
        copyAction = { source, destination ->
            val sourcePlatformFile = PlatformFile(
                file = source.toFile()
            )

            if (!destination.exists()) {
                source.copyAndContinue(
                    destination = destination,
                    onCopy = {
                        onFileAdded?.invoke(sourcePlatformFile)
                    }
                )
            } else {
                if (overwrite) {
                    source.copyAndContinue(
                        destination = destination,
                        onCopy = {
                            onFileOverwritten?.invoke(sourcePlatformFile)
                        }
                    )
                } else
                    CONTINUE
            }
        }
    )
}

private fun Path.copyAndContinue(
    destination: Path,
    onCopy: (() -> Unit)? = null
): CopyActionResult {
    this.copyTo(
        target = destination,
        overwrite = true
    )

    onCopy?.invoke()

    return CONTINUE
}