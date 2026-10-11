package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SyncManager {

    // TODO: TO USE NATIVE
    fun resolveFolderFiles(
        folder: PlatformFile
    ): List<PlatformFile> {
        val files = mutableListOf<PlatformFile>()

        val iterativeFiles = folder.list()
        iterativeFiles.forEach { file ->
            if (file.isDirectory()) {
                val innerFiles = resolveFolderFiles(
                    folder = file
                )

                files.addAll(innerFiles)
            } else
                files.add(file)
        }

        return files
    }

    // TODO: TO USE NATIVE
    fun resolveFolderTotalSize(
        folder: PlatformFile?
    ): Long {
        if (folder == null)
            return 0L

        val files = resolveFolderFiles(
            folder = folder
        )

        var size = 0L
        files.forEach { file ->
            size += if (file.isDirectory()) {
                resolveFolderTotalSize(
                    folder = file
                )
            } else
                file.size()
        }

        return size
    }

    suspend fun execSync(
        sourceFolder: PlatformFile,
        destinationFolder: PlatformFile,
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
                sourceFolder = sourceFolder,
                destinationFolder = destinationFolder,
                overwrite = overwrite,
                removeStale = removeStale,
                onFileSkipped = { destinationFile ->
                    marksProcessedThen(destinationFile) {
                        onFileSkipped?.invoke(it)
                    }
                },
                onFileAdded = { destinationFile ->
                    marksProcessedThen(destinationFile) {
                        onFileAdded?.invoke(it)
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
                    destinationFolder = destinationFolder,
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

// TODO: TO USE NATIVE
internal expect suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean = true,
    removeStale: Boolean = true,
    onFileAdded: ((PlatformFile) -> Unit)? = null,
    onFileSkipped: ((PlatformFile) -> Unit),
    onFileOverwritten: ((PlatformFile) -> Unit)? = null,
)

internal expect suspend fun handleStaleFileDeletion(
    file: PlatformFile
)