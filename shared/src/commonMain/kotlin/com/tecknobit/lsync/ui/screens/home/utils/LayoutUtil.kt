package com.tecknobit.lsync.ui.screens.home.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment

/**
 * Method used to resolve the history trailing padding for the current window size
 *
 * @return zero padding for expanded windows, or 16 density-independent pixels otherwise, as [Dp]
 */
@Composable
internal fun computePaddingEnd(): Dp {
    return responsiveAssignment(
        onExpandedSizeClass = { 0.dp },
        onMediumSizeClass = { 16.dp },
        onCompactSizeClass = { 16.dp }
    )
}