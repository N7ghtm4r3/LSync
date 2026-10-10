package com.tecknobit.lsync.models.enums

/**
 * The `TimeRange` enum is useful to represent the rolling time windows used to filter
 * synchronization history
 *
 * Each finite range is measured backwards from the query time, rather than from
 * calendar boundaries
 *
 * @property millis The duration of the time window in milliseconds; [ALL] uses [Long.MAX_VALUE]
 *
 * @author N7ghtm4r3 - Tecknobit
 */
enum class TimeRange(
    val millis: Long
) {

    /**
     * `TODAY` the rolling time window covering the last 24 hours
     */
    TODAY(
        millis = 86400L * 1000
    ),

    /**
     * `LAST_WEEK` the rolling time window covering the last 7 days
     */
    LAST_WEEK(
        millis = 86400L * 1000 * 7
    ),

    /**
     * `LAST_MONTH` the rolling time window covering the last 30 days
     */
    LAST_MONTH(
        millis = 86400L * 1000 * 30
    ),

    /**
     * `LAST_THREE_MONTH` the rolling time window covering the last 90 days
     */
    LAST_THREE_MONTH(
        millis = 86400L * 1000 * 90
    ),

    /**
     * `LAST_YEAR` the rolling time window covering the last 365 days
     */
    LAST_YEAR(
        millis = 86400L * 1000 * 365
    ),

    /**
     * `ALL` the time window used to include the complete synchronization history
     */
    ALL(
        millis = Long.MAX_VALUE
    )

}