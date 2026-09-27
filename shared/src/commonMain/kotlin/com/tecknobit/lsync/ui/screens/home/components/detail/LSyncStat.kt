package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.ui.screens.home.components.DetailCardColors
import com.tecknobit.lsync.ui.theme.LSyncTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
fun LSyncStat(
    modifier: Modifier = Modifier,
    accent: RikkaAccentPreset = RikkaAccentPreset.Blue,
    icon: ImageVector,
    title: StringResource,
    value: Long
) {
    LSyncStat(
        modifier = modifier,
        accent = accent,
        icon = icon,
        title = title,
        value = value.toString()
    )
}

@Composable
fun LSyncStat(
    modifier: Modifier = Modifier,
    accent: RikkaAccentPreset = RikkaAccentPreset.Blue,
    icon: ImageVector,
    title: StringResource,
    value: String
) {
    val titleText = stringResource(title)

    LSyncTheme(
        accent = accent
    ) {
        Card(
            modifier = modifier,
            variant = CardVariant.Elevated,
            colors = DetailCardColors
        ) {
            CardHeader {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = titleText,
                        tint = RikkaTheme.colors.onSurface
                    )

                    Text(
                        text = titleText,
                        variant = TextVariant.Small
                    )
                }
            }

            CardContent {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally),
                    text = value,
                    variant = TextVariant.H2,
                    color = RikkaTheme.colors.primary
                )
            }
        }
    }
}