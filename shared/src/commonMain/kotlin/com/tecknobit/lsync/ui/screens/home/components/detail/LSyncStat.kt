package com.tecknobit.lsync.ui.screens.home.components.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.tecknobit.lsync.ui.screens.home.components.DetailCardColors
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardFooter
import zed.rainxch.rikkaui.components.ui.card.CardVariant
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme
import kotlin.time.Duration.Companion.minutes

@Composable
fun LSyncStat(
    modifier: Modifier = Modifier,
    title: StringResource,
    value: Long
) {
    LSyncStat(
        modifier = modifier,
        title = title,
        value = HumanReadable.duration(
            value.minutes
        )
    )
}

@Composable
fun LSyncStat(
    modifier: Modifier = Modifier,
    title: StringResource,
    value: String
) {
    Card(
        modifier = modifier,
        variant = CardVariant.Elevated,
        colors = DetailCardColors
    ) {
        CardContent {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                text = value,
                variant = TextVariant.H2,
                color = RikkaTheme.colors.primary
            )
        }

        CardFooter {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                text = stringResource(title),
                variant = TextVariant.Small
            )
        }
    }
}