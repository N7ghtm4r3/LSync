package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Method used to provide the platform conversion of a path into a file reference
 *
 * @receiver The path to convert
 *
 * @return the platform file reference as [PlatformFile]
 */
expect fun String.toPlatformFile(): PlatformFile

fun PlatformFile.canBeOpen(): Boolean {
    return path.canBeOpen()
}

/**
 * Method used to provide the platform availability check for opening a path
 *
 * @receiver The path to check
 *
 * @return whether the platform permits the open action as [Boolean]
 */
expect fun String.canBeOpen(): Boolean

fun PlatformFile.open() {
    path.open()
}

/**
 * Method used to provide the platform open action for a path
 *
 * @receiver The path associated with the open action
 */
expect fun String.open()

/**
 * Method used to launch a directory picker asynchronously
 *
 * @receiver The string on which the picker action is invoked
 */
fun String.openAsDirectory() {
    val scope = CoroutineScope(Dispatchers.Default)

    scope.launch {
        FileKit.openDirectoryPicker()
    }
}