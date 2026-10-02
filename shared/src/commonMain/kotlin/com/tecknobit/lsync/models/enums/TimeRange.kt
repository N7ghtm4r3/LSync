package com.tecknobit.lsync.models.enums

enum class TimeRange(
    val millis: Long
) {

    TODAY(
        millis = 86400L * 1000
    ),

    LAST_WEEK(
        millis = 86400L * 1000 * 7
    ),

    LAST_MONTH(
        millis = 86400L * 1000 * 30
    ),

    LAST_THREE_MONTH(
        millis = 86400L * 1000 * 90
    ),

    LAST_YEAR(
        millis = 86400L * 1000 * 365
    ),

    ALL(
        millis = Long.MAX_VALUE
    )

}