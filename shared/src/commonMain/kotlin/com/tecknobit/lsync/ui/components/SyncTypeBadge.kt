package com.tecknobit.lsync.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.ui.theme.LSyncTheme
import com.tecknobit.lsync.ui.utils.resolveAccentColor
import com.tecknobit.lsync.ui.utils.resolveText
import zed.rainxch.rikkaui.components.ui.badge.Badge
import zed.rainxch.rikkaui.components.ui.badge.BadgeAnimation
import zed.rainxch.rikkaui.components.ui.badge.BadgeSize
import zed.rainxch.rikkaui.components.ui.badge.BadgeVariant
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.foundation.RikkaTheme

/**
 * Badge used as a marker for the synchronization direction and accent
 *
 * @param modifier The modifier to apply to the component
 * @param type The synchronization role represented by the badge
 */
@Composable
fun SyncTypeBadge(
    modifier: Modifier = Modifier,
    type: SyncType
) {
    LSyncTheme(
        accent = type.resolveAccentColor()
    ) {
        Badge(
            modifier = modifier,
            variant = BadgeVariant.Default,
            size = BadgeSize.Sm,
            animation = BadgeAnimation.Pulse
        ) {
            Text(
                text = type.resolveText(),
                color = RikkaTheme.colors.onPrimary
            )
        }
    }
}