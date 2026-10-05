package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SyncManager {

    fun resolveTotalFiles(
        folder: PlatformFile
    ): List<PlatformFile> {
        val files = mutableListOf<PlatformFile>()

        val iterativeFiles = folder.list()
        iterativeFiles.forEach { file ->
            if (file.isDirectory()) {
                val innerFiles = resolveTotalFiles(
                    folder = file
                )

                files.addAll(innerFiles)
            } else
                files.add(file)
        }

        return files
    }

    fun resolveTotalSize(
        folder: PlatformFile?
    ): Long {
        if (folder == null)
            return 0L

        val files = resolveTotalFiles(
            folder = folder
        )

        var size = 0L
        files.forEach { file ->
            size += if (file.isDirectory()) {
                resolveTotalSize(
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
        onFileAdded: ((PlatformFile) -> Unit)? = null,
        onFileRemoved: ((PlatformFile) -> Unit)? = null,
        onFileOverwritten: ((PlatformFile) -> Unit)? = null
    ) {
        withContext(Dispatchers.Default) {
            handleSync(
                sourceFolder = sourceFolder,
                destinationFolder = destinationFolder,
                overwrite = overwrite,
                removeStale = removeStale,
                onFileAdded = onFileAdded,
                onFileRemoved = onFileRemoved,
                onFileOverwritten = onFileOverwritten
            )
        }
    }

}

internal expect suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean = true,
    removeStale: Boolean = true,
    onFileAdded: ((PlatformFile) -> Unit)? = null,
    onFileRemoved: ((PlatformFile) -> Unit)? = null,
    onFileOverwritten: ((PlatformFile) -> Unit)? = null,
)