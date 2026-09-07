package com.tecknobit.lsync

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform