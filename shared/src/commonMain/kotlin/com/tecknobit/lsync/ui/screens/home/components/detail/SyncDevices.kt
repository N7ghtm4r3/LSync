package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pushpal.jetlime.EventPosition
import com.pushpal.jetlime.ItemsList
import com.pushpal.jetlime.JetLimeColumn
import com.pushpal.jetlime.JetLimeEvent
import com.pushpal.jetlime.JetLimeEventDefaults
import com.pushpal.jetlime.JetLimeRow
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.equinoxcompose.utilities.responsiveAssignment
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.ui.components.LSyncInformativeIcon
import com.tecknobit.lsync.ui.components.SyncTypeBadge
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge
import com.tecknobit.lsync.ui.theme.icons.FolderOpen
import com.tecknobit.lsync.ui.utils.prettyName
import com.tecknobit.lsync.ui.utils.resolveAccentColor
import com.tecknobit.lsync.ui.utils.resolveIcon
import com.tecknobit.lsync.utils.canBeOpen
import com.tecknobit.lsync.utils.open
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.open
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.button.ButtonSize
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardFooter
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

/**
 * Section used to display source and destination device details in an adaptive timeline
 *
 * @param modifier The modifier to apply to the component
 * @param lSync The synchronization providing the source and destination devices
 */
@Composable
@LayoutCoordinator
fun SyncDevices(
    modifier: Modifier = Modifier,
    lSync: LSync
) {
    val devices = ItemsList(
        listOf(
            lSync.sourceDevice,
            lSync.destinationDevice
        )
    )

    LSyncThemeBridge {
        ResponsiveContent(
            onExpandedSizeClass = {
                HorizontalSyncDevices(
                    modifier = modifier,
                    devices = devices
                )
            },
            onMediumSizeClass = {
                HorizontalSyncDevices(
                    modifier = modifier,
                    devices = devices
                )
            },
            onCompactSizeClass = {
                VerticalSyncDevices(
                    modifier = modifier,
                    devices = devices
                )
            }
        )
    }
}

/**
 * Section used to display synchronization devices in a horizontal timeline
 *
 * @param modifier The modifier to apply to the component
 * @param devices The source and destination device entries to display in order
 */
@Composable
private fun HorizontalSyncDevices(
    modifier: Modifier = Modifier,
    devices: ItemsList<LSync.SyncDevice>
) {
    val density = LocalDensity.current
    var cardWidth by remember { mutableStateOf(0.dp) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                val size = it.size

                with(density) {
                    cardWidth = size.width.toDp()
                }
            }
    ) {
        JetLimeRow(
            modifier = modifier,
            itemsList = devices,
            key = { index, device ->
                resolveSyncDeviceKey(
                    index = index,
                    device = device
                )
            },
        ) { _, device, position ->
            DeviceDetail(
                modifier = Modifier
                    .width((cardWidth / 2) - 5.dp),
                position = position,
                device = device
            )
        }
    }
}

/**
 * Section used to display synchronization devices in a vertical timeline
 *
 * @param modifier The modifier to apply to the component
 * @param devices The source and destination device entries to display in order
 */
@Composable
private fun VerticalSyncDevices(
    modifier: Modifier = Modifier,
    devices: ItemsList<LSync.SyncDevice>
) {
    JetLimeColumn(
        modifier = modifier,
        itemsList = devices,
        key = { index, device ->
            resolveSyncDeviceKey(
                index = index,
                device = device
            )
        },
    ) { _, device, position ->
        DeviceDetail(
            position = position,
            device = device
        )
    }
}

/**
 * Method used to create a timeline entry key from the device name and list position
 *
 * The position distinguishes source and destination entries with the same device name
 *
 * @param index The position of the device in the timeline list
 * @param device The device whose name contributes to the key
 *
 * @return the device name followed by its list position as [String]
 *
 * @since 1.0.0
 */
@Returner
private fun resolveSyncDeviceKey(
    index: Int,
    device: LSync.SyncDevice,
): String {
    return device.deviceName + index
}

/**
 * Component used to display a device name, platform, synchronization direction, folder path, and open action
 *
 * @param modifier The modifier to apply to the component
 * @param position The timeline position used to distinguish the source entry from the destination
 * @param device The device details to display
 */
@Composable
private fun DeviceDetail(
    modifier: Modifier = Modifier,
    position: EventPosition,
    device: LSync.SyncDevice
) {
    val isSource = !position.isNotStart()
    val paddingValues = resolvePaddingValues(
        isSource = isSource
    )

    JetLimeEvent(
        style = JetLimeEventDefaults.eventStyle(
            position = position,
        ),
    ) {
        val type = device.type
        val folder = device.folder
        val syncType = if (isSource)
            DESTINATION
        else
            SyncType.SOURCE

        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(paddingValues),
            variant = CardVariant.Elevated,
            colors = DetailCardColors
        ) {
            CardHeader {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SyncTypeBadge(
                            type = syncType
                        )

                        Text(
                            text = device.deviceName,
                            variant = TextVariant.Large,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        LSyncInformativeIcon(
                            accent = type.resolveAccentColor(),
                            imageVector = type.resolveIcon(),
                            infoText = type.prettyName()
                        )
                    }
                }
            }

            CardContent {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LSyncThemeBridge(
                        accent = syncType.resolveAccentColor()
                    ) {
                        Icon(
                            imageVector = FolderOpen,
                            contentDescription = folder,
                            tint = RikkaTheme.colors.primary
                        )
                    }

                    Text(
                        text = folder,
                        variant = TextVariant.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.MiddleEllipsis
                    )
                }
            }

            CardFooter {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        size = ButtonSize.Lg,
                        enabled = folder.canBeOpen(),
                        onClick = { folder.open() }
                    ) {
                        Text(
                            text = stringResource(Res.string.open)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Method used to resolve spacing between source and destination device cards
 *
 * @param isSource Whether the card represents the source entry
 *
 * @return the horizontal or vertical card spacing for the current window size as [PaddingValues]
 */
@Composable
private fun resolvePaddingValues(
    isSource: Boolean
): PaddingValues {
    val horizontalPadded = PaddingValues(
        start = if (isSource)
            5.dp
        else
            0.dp,
        end = if (!isSource)
            5.dp
        else
            0.dp
    )

    return responsiveAssignment(
        onExpandedSizeClass = { horizontalPadded },
        onMediumSizeClass = { horizontalPadded },
        onCompactSizeClass = {
            PaddingValues(
                top = if (isSource)
                    5.dp
                else
                    0.dp,
                bottom = if (!isSource)
                    5.dp
                else
                    0.dp
            )
        }
    )
}
