package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

expect fun String.toPlatformFile(): PlatformFile

fun PlatformFile.canBeOpen(): Boolean {
    return path.canBeOpen()
}

expect fun String.canBeOpen(): Boolean

fun PlatformFile.open() {
    path.open()
}

expect fun String.open()

fun String.openAsDirectory() {
    val scope = CoroutineScope(Dispatchers.Default)

    scope.launch {
        FileKit.openDirectoryPicker()
    }
}