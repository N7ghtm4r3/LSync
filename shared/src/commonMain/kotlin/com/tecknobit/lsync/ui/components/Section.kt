package com.tecknobit.lsync.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.LocalContentColor

/**
 * Section used to group related content under a compact title
 *
 * @param icon The optional icon displayed beside the title
 * @param title The resource used for the section title
 * @param titleVariant The typography variant applied to the title
 * @param verticalArrangement The vertical arrangement of the title and content
 * @param content The content displayed below the section title
 */
@Composable
fun Subsection(
    icon: ImageVector? = null,
    title: StringResource,
    titleVariant: TextVariant = TextVariant.Muted,
    verticalArrangement: Arrangement.HorizontalOrVertical = Arrangement.spacedBy(5.dp),
    content: @Composable () -> Unit,
) {
    Section(
        icon = icon,
        title = title,
        titleVariant = titleVariant,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

/**
 * Section used to display a title, an optional icon, and related content
 *
 * @param icon The optional icon displayed beside the title
 * @param title The resource used for the section title
 * @param titleVariant The typography variant applied to the title
 * @param verticalArrangement The vertical arrangement of the title and content
 * @param content The content displayed below the section title
 */
@Composable
fun Section(
    icon: ImageVector? = null,
    title: StringResource,
    titleVariant: TextVariant = TextVariant.H3,
    verticalArrangement: Arrangement.HorizontalOrVertical = Arrangement.spacedBy(16.dp),
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = verticalArrangement
    ) {
        val titleText = stringResource(title)

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            icon?.let {
                Icon(
                    modifier = Modifier
                        .size(20.dp),
                    imageVector = it,
                    contentDescription = titleText,
                    tint = LocalContentColor.current
                )
            }

            Text(
                text = titleText,
                variant = titleVariant
            )
        }

        content()
    }
}