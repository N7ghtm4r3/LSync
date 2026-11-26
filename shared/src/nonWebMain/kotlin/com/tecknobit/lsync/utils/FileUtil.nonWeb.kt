package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openFileWithDefaultApplication
import io.github.vinceglb.filekit.exists

/**
 * Method used to create a platform file reference from a path
 *
 * @receiver The file or directory path
 *
 * @return the file reference for the supplied path as [PlatformFile]
 */
actual fun String.toPlatformFile(): PlatformFile {
    return PlatformFile(this)
}

/**
 * Method used to check whether the path exists before enabling the open action
 *
 * @receiver The file or directory path to check
 *
 * @return whether the referenced entry exists as [Boolean]
 */
actual fun String.canBeOpen(): Boolean {
    val file = toPlatformFile()

    return file.exists()
}

/**
 * Method used to open a file or directory with the platform default application
 *
 * @receiver The file or directory path to open
 */
actual fun String.open() {
    val file = toPlatformFile()

    FileKit.openFileWithDefaultApplication(file)
}