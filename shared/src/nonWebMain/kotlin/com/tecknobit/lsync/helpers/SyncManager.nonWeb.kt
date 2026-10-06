package com.tecknobit.lsync.helpers

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.delete

internal actual suspend fun handleStaleFileDeletion(
    file: PlatformFile
) {
    file.delete(
        recursively = true
    )
}