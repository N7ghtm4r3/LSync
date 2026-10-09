package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openFileWithDefaultApplication
import io.github.vinceglb.filekit.exists

actual fun String.toPlatformFile(): PlatformFile {
    return PlatformFile(this)
}

actual fun String.canBeOpen(): Boolean {
    val file = toPlatformFile()

    return file.exists()
}

actual fun String.open() {
    val file = toPlatformFile()

    FileKit.openFileWithDefaultApplication(file)
}