package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

expect fun String.toPlatformFile(): PlatformFile

expect fun String.canBeOpen(): Boolean

expect fun String.open()

fun String.openAsDirectory() {
    val scope = CoroutineScope(Dispatchers.Default)

    scope.launch {
        FileKit.openDirectoryPicker()
    }
}