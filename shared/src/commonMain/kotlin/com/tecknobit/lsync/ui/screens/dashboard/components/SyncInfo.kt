package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
fun StatInfo(
    modifier: Modifier = Modifier,
    header: StringResource,
    value: Long
) {
    StatInfo(
        modifier = modifier,
        header = header,
        value = value.toString()
    )
}

@Composable
fun StatInfo(
    modifier: Modifier = Modifier,
    header: StringResource,
    value: String
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = stringResource(header),
            variant = TextVariant.Small,
            color = RikkaTheme.colors.primary
        )

        Text(
            text = value,
            variant = TextVariant.H4,
        )
    }
}