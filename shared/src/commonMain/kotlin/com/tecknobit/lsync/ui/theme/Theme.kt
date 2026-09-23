package com.tecknobit.lsync.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme

@Composable
fun LSyncTheme(
    content: @Composable () -> Unit
) {
    ShadcnTheme(
        isDark = isDarkTheme()
    ) {
        content()
    }
}

// TODO: TO ADOPT WITH USER THEME ALSO 
@Composable
fun isDarkTheme(): Boolean {
    return isSystemInDarkTheme()
}