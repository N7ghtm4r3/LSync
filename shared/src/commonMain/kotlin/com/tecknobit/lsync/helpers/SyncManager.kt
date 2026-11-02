package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.isRegularFile
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.sizeRecursively
import io.github.vinceglb.filekit.walk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The `SyncManager` object allows to inspect synchronization folders and coordinate platform file operations
 *
 * @author N7ghtm4r3 - Tecknobit
 */
object SyncManager {

    /**
     * Method used to retrieve the entries contained in a folder and its subfolders
     *
     * @param folder The folder to traverse
     * @param countDirectories Whether directories should be included in the returned entries
     *
     * @return the recursively collected entries as [List] of [PlatformFile]
     */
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

    /**
     * Method used to calculate the total size of the files contained in a folder
     *
     * @param folder The folder to inspect, or `null` to return zero
     *
     * @return the total file size in bytes as [Long]
     */
    suspend fun resolveFolderTotalSize(
        folder: PlatformFile?
    ): Long {
        if(folder == null)
            return 0L

        return folder.sizeRecursively()
    }

    /**
     * Method used to coordinate synchronization and optional stale-file removal
     *
     * File operations and callbacks run on the default dispatcher. Paths reported as processed, added,
     * skipped, or overwritten are retained when stale-file removal is enabled
     *
     * @param source The folder providing the files to synchronize
     * @param destination The folder receiving the synchronized files
     * @param overwrite Whether existing destination files may be replaced
     * @param removeStale Whether destination files outside the processed paths should be removed
     * @param onFileSkipped The optional callback for a destination file retained without copying
     * @param onFileAdded The optional callback invoked after a file is added to the destination
     * @param onFileRemoved The optional callback invoked after the platform deletion handler returns
     * @param onFileOverwritten The optional callback invoked after a destination file is overwritten
     */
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

    /**
     * Method used to process destination files whose paths were not retained during synchronization
     *
     * @param integratedFiles The destination paths to retain
     * @param destinationFolder The folder to inspect recursively
     * @param onFileRemoved The optional callback invoked after the platform deletion handler returns
     */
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

/**
 * Method used to provide the platform synchronization hook for the selected entries
 *
 * @param source The source entry to synchronize recursively
 * @param destination The destination entry receiving the synchronized content
 * @param overwrite Whether existing destination files may be replaced
 * @param onDirectoryProcessed The optional callback marking processed directories and preserved entries
 * @param onFileAdded The optional callback invoked after a file is added to the destination
 * @param onFileSkipped The callback receiving a destination file retained without copying
 * @param onFileOverwritten The optional callback invoked after a destination file is overwritten
 */
internal expect suspend fun handleSync(
    source: PlatformFile,
    destination: PlatformFile,
    overwrite: Boolean = true,
    onDirectoryProcessed: ((PlatformFile) -> Unit)? = null,
    onFileAdded: ((PlatformFile) -> Unit)? = null,
    onFileSkipped: ((PlatformFile) -> Unit),
    onFileOverwritten: ((PlatformFile) -> Unit)? = null,
)

/**
 * Method used to report a regular file for preservation during synchronization
 *
 * No callback runs for other entry types or when [preserve] is `null`
 *
 * @receiver The destination entry to retain in its original form
 * @param preserve The optional callback receiving the regular file to preserve
 */
internal fun PlatformFile.preserveAsOriginal(
    preserve: ((PlatformFile) -> Unit)?,
) {
    if(!this.isRegularFile() || preserve == null)
        return

    preserve(this)
}

/**
 * Method used to report a directory and its recursive contents for preservation during synchronization
 *
 * The directory is reported before the entries yielded by [walk]. No traversal occurs when the receiver
 * is not a directory or [preserve] is `null`
 *
 * @receiver The destination directory whose original contents should be retained
 * @param preserve The optional callback receiving the directory and each traversed entry
 */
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

/**
 * Method used to provide the platform deletion hook for a stale destination file
 *
 * @param file The destination file selected for removal
 */
internal expect suspend fun handleStaleFileDeletion(
    file: PlatformFile
)