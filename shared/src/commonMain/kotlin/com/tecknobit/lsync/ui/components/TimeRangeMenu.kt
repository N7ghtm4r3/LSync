package com.tecknobit.lsync.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.ui.theme.icons.ListClocks
import com.tecknobit.lsync.ui.utils.prettyName
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.filter_by_time_range
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.PopupAnimation
import zed.rainxch.rikkaui.components.ui.dropdown.DropdownMenu
import zed.rainxch.rikkaui.components.ui.dropdown.DropdownMenuItem
import zed.rainxch.rikkaui.components.ui.fab.Fab
import zed.rainxch.rikkaui.components.ui.fab.FabSize

/**
 * Component used to select the rolling time window applied to history filtering
 *
 * @param modifier The modifier to apply to the component
 * @param onSelected The callback invoked when a time window is selected
 */
@Composable
fun TimeRangeMenu(
    modifier: Modifier = Modifier,
    onSelected: (TimeRange) -> Unit,
) {
    var open by remember { mutableStateOf(false) }

    DropdownMenu(
        modifier = modifier,
        expanded = open,
        onDismiss = { open = false },
        animation = PopupAnimation.FadeExpand,
        trigger = {
            Fab(
                icon = ListClocks,
                size = FabSize.Small,
                label = stringResource(Res.string.filter_by_time_range),
                onClick = { open = true }
            )
        },
    ) {
        TimeRange.entries.forEach { timeRange ->
            DropdownMenuItem(
                text = timeRange
                    .prettyName()
                    .replace("_", " "),
                onClick = {
                    onSelected(timeRange)

                    open = false
                }
            )
        }
    }
}