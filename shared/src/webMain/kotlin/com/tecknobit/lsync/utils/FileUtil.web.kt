package com.tecknobit.lsync.utils

import io.github.vinceglb.filekit.PlatformFile

actual fun String.toPlatformFile(): PlatformFile {
    throw IllegalStateException("Could not convert into PlatformFile")
}

actual fun String.canBeOpen(): Boolean {
    return true
}

actual fun String.open() {
    openAsDirectory()
}