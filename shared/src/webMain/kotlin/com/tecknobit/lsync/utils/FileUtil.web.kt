package com.tecknobit.lsync.utils

actual fun String.canBeOpen(): Boolean {
    return true
}

// TODO: TO REMOVE IF FileKit exposes it
actual fun String.open() {
    openAsDirectory()
}