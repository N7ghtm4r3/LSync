package com.tecknobit.lsync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.components.InformativeIcon
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset
import zed.rainxch.rikkaui.foundation.RikkaTheme

/**
 * Component used to display an informative icon within an accent-colored container
 *
 * @param modifier The modifier to apply to the component
 * @param accent The accent preset used by the icon container
 * @param imageVector The vector icon to display
 * @param infoText The descriptive text supplied to the informative icon
 * @param iconSize The size of the displayed icon
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LSyncInformativeIcon(
    modifier: Modifier = Modifier,
    accent: RikkaAccentPreset = RikkaAccentPreset.Blue,
    imageVector: ImageVector,
    infoText: String,
    iconSize: Dp = 24.dp
) {
    LSyncThemeBridge(
        accent = accent
    ) {
        Box(
            modifier = modifier
                .clip(RikkaTheme.shapes.md)
                .background(
                    color = RikkaTheme.colors.primary
                ),
            contentAlignment = Alignment.Center
        ) {
            InformativeIcon(
                modifier = Modifier
                    .padding(
                        all = 4.dp
                    ),
                imageVector = imageVector,
                infoText = infoText,
                tint = RikkaTheme.colors.onPrimary,
                size = iconSize
            )
        }
    }
}