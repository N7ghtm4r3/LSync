package com.tecknobit.lsync.ui.screens.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcore.annotations.Implementation
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.card.Card
import zed.rainxch.rikkaui.components.ui.card.CardContent
import zed.rainxch.rikkaui.components.ui.card.CardHeader
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

/**
 * `InfoCardHeight` the shared height of dashboard statistic cards
 */
private val InfoCardHeight = 105.dp

/**
 * Component used to display a dashboard statistic as text in a titled card
 *
 * @param modifier The modifier to apply to the component
 * @param icon The icon representing the statistic
 * @param header The resource used for the statistic header
 * @param value The value displayed using its string representation
 */
@Composable
fun StatInfo(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    header: StringResource,
    value: Any,
) {
    StatInfoImpl(
        modifier = modifier,
        icon = icon,
        header = header
    ) {
        Text(
            text = value.toString(),
            variant = TextVariant.H4,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Component used to display custom dashboard statistic content in a titled card
 *
 * @param modifier The modifier to apply to the component
 * @param icon The icon representing the statistic
 * @param header The resource used for the statistic header
 * @param content The content displayed in the vertically centered statistic column
 */
@Composable
fun DynamicStatInfo(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    header: StringResource,
    content: @Composable ColumnScope.() -> Unit,
) {
    StatInfoImpl(
        modifier = modifier,
        icon = icon,
        header = header,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                content = content
            )
        }
    )
}

/**
 * Component used to provide the shared header and content layout for dashboard statistics
 *
 * @param modifier The modifier to apply to the component
 * @param icon The icon representing the statistic
 * @param header The resource used for the statistic header
 * @param content The content displayed below the statistic header
 */
@Composable
@Implementation
private fun StatInfoImpl(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    header: StringResource,
    content: @Composable () -> Unit,
) {
    val headerText = stringResource(header)
    val contentColor = RikkaTheme.colors.primary

    Card(
        modifier = modifier
            .height(InfoCardHeight)
    ) {
        CardHeader {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = headerText,
                    tint = contentColor
                )

                Text(
                    text = headerText,
                    variant = TextVariant.Small,
                    color = contentColor
                )
            }
        }

        CardContent {
            content()
        }
    }
}