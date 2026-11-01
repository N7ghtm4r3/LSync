package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.isRegularFile
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.sizeRecursively
import io.github.vinceglb.filekit.walk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SyncManager {

    fun resolveFolderFiles(
        folder: PlatformFile,
        countDirectories: Boolean = true
    ): List<PlatformFile> {
        val folderFilesSeq = folder.walk()
        val folderFiles = folderFilesSeq.toList()

        return folderFiles.filter { file ->
            countDirectories || !file.isDirectory()
        }
    }

    suspend fun resolveFolderTotalSize(
        folder: PlatformFile?
    ): Long {
        if(folder == null)
            return 0L

        return folder.sizeRecursively()
    }

    suspend fun execSync(
        source: PlatformFile,
        destination: PlatformFile,
        overwrite: Boolean = true,
        removeStale: Boolean = true,
        onFileSkipped: ((PlatformFile) -> Unit)? = null,
        onFileAdded: ((PlatformFile) -> Unit)? = null,
        onFileRemoved: ((PlatformFile) -> Unit)? = null,
        onFileOverwritten: ((PlatformFile) -> Unit)? = null,
    ) {
        val processedFiles = hashSetOf<String>()
        val marksProcessedThen: (PlatformFile, ((PlatformFile) -> Unit)?) -> Unit =
            { processedFile, onProcessed ->
                processedFiles.add(processedFile.path)

                onProcessed?.invoke(processedFile)
            }

        withContext(Dispatchers.Default) {
            handleSync(
                source = source,
                destination = destination,
                overwrite = overwrite,
                onDirectoryProcessed = { directory ->
                    marksProcessedThen(directory, {})
                },
                onFileAdded = { destinationFile ->
                    marksProcessedThen(destinationFile) {
                        onFileAdded?.invoke(it)
                    }
                },
                onFileSkipped = { destinationFile ->
                    marksProcessedThen(destinationFile) {
                        onFileSkipped?.invoke(it)
                    }
                },
                onFileOverwritten = { destinationFile ->
                    marksProcessedThen(destinationFile) {
                        onFileOverwritten?.invoke(it)
                    }
                }
            )

            if (removeStale) {
                execStaleFilesDeletion(
                    integratedFiles = processedFiles,
                    destinationFolder = destination,
                    onFileRemoved = onFileRemoved
                )
            }
        }
    }

    private suspend fun execStaleFilesDeletion(
        integratedFiles: HashSet<String>,
        destinationFolder: PlatformFile,
        onFileRemoved: ((PlatformFile) -> Unit)? = null,
    ) {
        val destinationFolderFiles = resolveFolderFiles(
            folder = destinationFolder
        )

        destinationFolderFiles.forEach { destinationFile ->
            val path = destinationFile.path
            if (integratedFiles.contains(path))
                return@forEach

            handleStaleFileDeletion(
                file = destinationFile
            )

            onFileRemoved?.invoke(destinationFile)
        }
    }

}

internal expect suspend fun handleSync(
    source: PlatformFile,
    destination: PlatformFile,
    overwrite: Boolean = true,
    onDirectoryProcessed: ((PlatformFile) -> Unit)? = null,
    onFileAdded: ((PlatformFile) -> Unit)? = null,
    onFileSkipped: ((PlatformFile) -> Unit),
    onFileOverwritten: ((PlatformFile) -> Unit)? = null,
)

internal fun PlatformFile.preserveAsOriginal(
    preserve: ((PlatformFile) -> Unit)?,
) {
    if(!this.isRegularFile() || preserve == null)
        return

    preserve(this)
}

internal fun PlatformFile.preserveDirectoryAsOriginal(
    preserve: ((PlatformFile) -> Unit)?,
) {
    if(!this.isDirectory() || preserve == null)
        return

    preserve(this)

    val filesSeq = this.walk()
    filesSeq.forEach { file ->
        preserve(file)
    }
}

internal expect suspend fun handleStaleFileDeletion(
    file: PlatformFile
)