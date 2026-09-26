package com.tecknobit.lsync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import com.tecknobit.lsync.ui.theme.LSyncTheme
import com.tecknobit.lsync.ui.theme.icons.DestinationDevice
import com.tecknobit.lsync.ui.theme.icons.SourceDevice
import com.tecknobit.lsync.ui.utils.prettyName
import com.tecknobit.lsync.ui.utils.resolveAccentColor
import kotlinx.coroutines.launch
import zed.rainxch.rikkaui.components.ui.icon.Icon
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
fun SyncTypeIcon(
    modifier: Modifier = Modifier,
    type: SyncType
) {
    val state = rememberTooltipState()
    val scope = rememberCoroutineScope()

    LSyncTheme(
        accent = type.resolveAccentColor()
    ) {
        TooltipBox(
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                positioning = TooltipAnchorPosition.Above
            ),
            state = state,
            tooltip = {
                PlainTooltip(
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = RikkaTheme.colors.primary,
                            shape = RikkaTheme.shapes.md
                        ),
                    containerColor = RikkaTheme.colors.surface,
                    contentColor = RikkaTheme.colors.onSurface
                ) {
                    Text(
                        text = type.prettyName(),
                        variant = TextVariant.Small
                    )
                }
            }
        ) {
            Box(
                modifier = modifier
                    .clip(RikkaTheme.shapes.md)
                    .background(
                        color = RikkaTheme.colors.primary
                    )
                    .clickable {
                        scope.launch {
                            state.show()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier
                        .padding(
                            all = 5.dp
                        )
                        .size(20.dp),
                    imageVector = when (type) {
                        SOURCE -> SourceDevice
                        DESTINATION -> DestinationDevice
                    },
                    contentDescription = type.name,
                    tint = RikkaTheme.colors.onPrimary
                )
            }
        }
    }
}