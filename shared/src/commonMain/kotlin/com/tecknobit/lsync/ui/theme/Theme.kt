package com.tecknobit.lsync.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset
import zed.rainxch.rikkaui.foundation.RikkaPalette
import zed.rainxch.rikkaui.foundation.RikkaStylePreset
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
fun LSyncTheme(
    accent: RikkaAccentPreset = RikkaAccentPreset.Blue,
    content: @Composable () -> Unit
) {
    RikkaTheme(
        palette = RikkaPalette.Neutral,
        accent = accent,
        preset = RikkaStylePreset.Aurora,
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