package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcore.time.TimeFormatter.toDateString
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.ui.components.SyncTypeBadge
import com.tecknobit.lsync.ui.components.SyncTypeIcon
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant

@Composable
fun LSyncCard(
    modifier: Modifier = Modifier,
    lSync: LSync,
    onClick: () -> Unit
) {
    Card (
        modifier = modifier
            .fillMaxWidth(),
        animation = CardAnimation.Hover,
        label = lSync.targetDevice,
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
                        type = lSync.type
                    )

                    Text(
                        text = lSync.targetDevice,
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
                        type = lSync.type
                    )
                }
            }

            Text(
                text = lSync.timestamp.toDateString(),
                variant = TextVariant.Small
            )
        }

        CardContent {

        }
    }
}