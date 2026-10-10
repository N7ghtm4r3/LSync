package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.PlatformFile

/**
 * Method used to handle path-to-file conversion on the web platform
 *
 * @receiver The path supplied for conversion
 *
 * @throws IllegalStateException when path-to-file conversion is requested
 */
actual fun String.toPlatformFile(): PlatformFile {
    throw IllegalStateException("Could not convert into PlatformFile")
}

/**
 * Method used to enable the web directory-picker action for a path
 *
 * @receiver The path associated with the open action
 *
 * @return whether the directory-picker action is enabled as [Boolean]
 */
actual fun String.canBeOpen(): Boolean {
    return true
}

/**
 * Method used to launch the web directory-picker action
 *
 * @receiver The path associated with the picker action
 */
actual fun String.open() {
    openAsDirectory()
}