package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.size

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
        files: List<PlatformFile>
    ): Long {
        var size = 0L
        files.forEach { file ->
            size += if (file.isDirectory()) {
                resolveTotalSize(
                    files = file.list()
                )
            } else
                file.size()
        }

        return size
    }

    fun indexFiles(
        folder: PlatformFile
    ): HashMap<String, PlatformFile> {
        val index = hashMapOf<String, PlatformFile>()
        val files = resolveTotalFiles(
            folder = folder
        )

        files.forEach { file ->
            index[file.path] = file
        }

        return index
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

internal expect suspend fun handleSync(
    sourceFolder: PlatformFile,
    destinationFolder: PlatformFile,
    overwrite: Boolean = true,
    removeStale: Boolean = true,
    onFileAdded: ((PlatformFile) -> Unit)? = null,
    onFileRemoved: ((PlatformFile) -> Unit)? = null,
    onFileOverwritten: ((PlatformFile) -> Unit)? = null,
)