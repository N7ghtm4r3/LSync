package com.tecknobit.lsync.ui.theme

import androidx.compose.runtime.Composable
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme

@Composable
fun LSyncTheme(
    content: @Composable () -> Unit
) {
    ShadcnTheme {
        content()
    }
}