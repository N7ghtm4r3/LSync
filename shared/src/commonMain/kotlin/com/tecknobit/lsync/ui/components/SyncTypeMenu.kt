package com.tecknobit.lsync.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.ui.theme.icons.FilterFilled
import com.tecknobit.lsync.ui.utils.prettyName
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.filter_by_device
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.PopupAnimation
import zed.rainxch.rikkaui.components.ui.dropdown.DropdownMenu
import zed.rainxch.rikkaui.components.ui.dropdown.DropdownMenuItem
import zed.rainxch.rikkaui.components.ui.fab.Fab
import zed.rainxch.rikkaui.components.ui.fab.FabSize

/**
 * Component used to select the synchronization role applied to history filtering
 *
 * @param modifier The modifier to apply to the component
 * @param onTypeSelected The callback invoked when a synchronization role is selected
 */
@Composable
fun SyncTypeMenu(
    modifier: Modifier = Modifier,
    onTypeSelected: (SyncType) -> Unit,
) {
    var open by remember { mutableStateOf(false) }

    DropdownMenu(
        modifier = modifier,
        expanded = open,
        onDismiss = { open = false },
        animation = PopupAnimation.FadeExpand,
        trigger = {
            Fab(
                icon = FilterFilled,
                size = FabSize.Small,
                label = stringResource(Res.string.filter_by_device),
                onClick = { open = true }
            )
        },
    ) {
        SyncType.entries.forEach { type ->
            DropdownMenuItem(
                text = type.prettyName(),
                onClick = {
                    onTypeSelected(type)

                    open = false
                }
            )
        }
    }
}