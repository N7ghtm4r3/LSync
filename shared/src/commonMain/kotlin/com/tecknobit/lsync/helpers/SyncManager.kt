package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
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
            if (file.isDirectory()) {
                size += resolveTotalSize(
                    files = file.list()
                )
            } else
                size += file.size()
        }

        return size
    }

}