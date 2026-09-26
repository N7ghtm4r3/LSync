package com.tecknobit.lsync.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import zed.rainxch.rikkaui.foundation.RikkaTheme

val EmptyStateTitle: TextStyle
    @Composable get() = RikkaTheme.typography.p.copy(
        fontWeight = FontWeight.Bold,
        color = RikkaTheme.colors.onBackground
    )