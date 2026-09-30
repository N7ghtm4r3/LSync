package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openFileWithDefaultApplication
import io.github.vinceglb.filekit.exists

actual fun String.canBeOpen(): Boolean {
    val file = PlatformFile(this)

    return file.exists()
}

// TODO: TO REMOVE IF FileKit exposes it
actual fun String.open() {
    val file = PlatformFile(this)

    FileKit.openFileWithDefaultApplication(file)
}