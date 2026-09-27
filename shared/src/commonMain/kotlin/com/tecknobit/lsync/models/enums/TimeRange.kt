package com.tecknobit.lsync.models.enums

enum class TimeRange(
    val millis: Long
) {

    TODAY(
        millis = 86400 * 1000
    ),

    LAST_WEEK(
        millis = 86400 * 1000 * 7
    ),

    LAST_MONTH(
        millis = 86400 * 1000 * 30
    ),

    LAST_THREE_MONTH(
        millis = 86400 * 1000 * 30 * 3
    ),

    LAST_YEAR(
        millis = 86400 * 1000 * 30 * 12
    ),

    ALL(
        millis = 0
    )

}