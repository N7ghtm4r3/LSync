package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.ui.components.LSyncInformativeIcon
import com.tecknobit.lsync.ui.components.SyncTypeBadge
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge
import com.tecknobit.lsync.ui.utils.prettyName
import com.tecknobit.lsync.ui.utils.resolveAccentColor
import com.tecknobit.lsync.ui.utils.resolveIcon
import com.tecknobit.lsync.utils.canBeOpen
import com.tecknobit.lsync.utils.open
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant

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
                it
                val size = it.size

                with(density) {
                    cardWidth = size.width.toDp()
                }
            }
    ) {
        JetLimeRow(
            modifier = modifier,
            itemsList = devices,
            key = { _, device -> device.deviceName },
        ) { _, device, position ->
            DeviceDetail(
                modifier = Modifier
                    .width((cardWidth / 2) - 10.dp),
                position = position,
                device = device
            )
        }
    }
}

@Composable
private fun VerticalSyncDevices(
    modifier: Modifier = Modifier,
    devices: ItemsList<LSync.SyncDevice>
) {
    JetLimeColumn(
        modifier = modifier,
        itemsList = devices,
        key = { _, device -> device.deviceName },
    ) { _, device, position ->
        DeviceDetail(
            position = position,
            device = device
        )
    }
}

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
        val folder = device.folder

        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(paddingValues),
            variant = CardVariant.Elevated,
            colors = DetailCardColors,
            onClick = if (folder.canBeOpen()) {
                {
                    folder.open()
                }
            } else
                null
        ) {
            CardHeader {
                SyncTypeBadge(
                    type = if (isSource)
                        DESTINATION
                    else
                        SyncType.SOURCE
                )

                Text(
                    text = device.deviceName,
                    variant = TextVariant.Large,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }

            CardContent {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val type = device.type
                    LSyncInformativeIcon(
                        accent = type.resolveAccentColor(),
                        imageVector = type.resolveIcon(),
                        infoText = type.prettyName()
                    )

                    Text(
                        text = device.folder,
                        variant = TextVariant.P
                    )
                }
            }
        }
    }
}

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
