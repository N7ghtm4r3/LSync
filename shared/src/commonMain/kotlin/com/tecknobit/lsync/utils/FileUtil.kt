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

/**
 * Method used to check whether the platform enables the open action for a file path
 *
 * Native platforms check whether the path exists. The web platform always enables its picker action
 *
 * @receiver The file reference whose path is checked
 *
 * @return whether the platform enables the open action as [Boolean]
 *
 * @since 1.0.0
 */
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

/**
 * Method used to invoke the platform open action for a file path
 *
 * Native platforms use the default application. The web platform launches a directory picker
 *
 * @receiver The file reference whose path is supplied to the open action
 *
 * @since 1.0.0
 */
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