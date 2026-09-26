package com.tecknobit.lsync.ui.utils

fun Enum<*>.prettyName(): String {
    return name
        .lowercase()
        .replaceFirstChar { it.uppercase() }
}