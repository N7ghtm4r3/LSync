package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pushpal.jetlime.EventPosition
import com.pushpal.jetlime.ItemsList
import com.pushpal.jetlime.JetLimeColumn
import com.pushpal.jetlime.JetLimeEvent
import com.pushpal.jetlime.JetLimeEventDefaults
import com.pushpal.jetlime.JetLimeRow
import com.tecknobit.equinoxcompose.utilities.LayoutCoordinator
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.ui.components.LSyncInformativeIcon
import com.tecknobit.lsync.ui.theme.LSyncThemeBridge
import com.tecknobit.lsync.ui.utils.prettyName
import com.tecknobit.lsync.ui.utils.resolveAccentColor
import com.tecknobit.lsync.ui.utils.resolveIcon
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
    JetLimeRow(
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
    position: EventPosition,
    device: LSync.SyncDevice
) {
    JetLimeEvent(
        style = JetLimeEventDefaults.eventStyle(
            position = position,
        ),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            variant = CardVariant.Elevated
        ) {
            CardHeader {
                Text(
                    text = device.deviceName,
                    variant = TextVariant.Large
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
                        variant = TextVariant.Muted
                    )
                }
            }
        }
    }
}