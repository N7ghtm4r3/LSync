package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardAnimation
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text

@Composable
fun SyncTargetSelector(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        variant = CardVariant.Elevated,
        animation = CardAnimation.Hover,
        onClick = {

        }
    ) {
        CardHeader {
            Text(
                text = "egwegw"
            )
        }
    }
}