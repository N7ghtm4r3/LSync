package com.tecknobit.lsync.ui.components.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.ui.components.SyncTypeBadge
import com.tecknobit.lsync.ui.components.SyncTypeIcon
import nl.jacobras.humanreadable.HumanReadable
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import kotlin.time.Instant

@Composable
fun LSyncHistoryRecordCard(
    modifier: Modifier = Modifier,
    lSyncHistoryRecord: LSyncHistoryRecord,
    onClick: (() -> Unit)? = null
) {
    val targetDeviceName = lSyncHistoryRecord.targetDevice.deviceName

    Card (
        modifier = modifier
            .fillMaxWidth(),
        animation = CardAnimation.Hover,
        label = targetDeviceName,
        onClick = onClick
    ) {
        CardHeader {
            Row (
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SyncTypeBadge(
                        type = lSyncHistoryRecord.type
                    )

                    Text(
                        text = targetDeviceName,
                        variant = TextVariant.Large,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column (
                    modifier = Modifier
                        .weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    SyncTypeIcon(
                        type = lSyncHistoryRecord.type
                    )
                }
            }

            Text(
                text = HumanReadable.timeAgo(
                    instant = Instant.fromEpochMilliseconds(
                        epochMilliseconds = lSyncHistoryRecord.timestamp
                    )
                ),
                variant = TextVariant.Small
            )
        }
    }
}