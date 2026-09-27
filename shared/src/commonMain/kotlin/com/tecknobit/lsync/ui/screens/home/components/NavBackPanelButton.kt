@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.utilities.CompactClassComponent
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.lsync.ui.theme.icons.MaterialIconsArrowBackIos
import kotlinx.coroutines.launch
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.nav_back
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
@CompactClassComponent
fun NavBackPanelButton(
    modifier: Modifier = Modifier,
    navigator: ThreePaneScaffoldNavigator<Any>
) {
    val scope = rememberCoroutineScope()

    ResponsiveContent(
        onExpandedSizeClass = {},
        onMediumSizeClass = {},
        onCompactSizeClass = {
            Button(
                modifier = modifier,
                onClick = {
                    scope.launch {
                        navigator.navigateBack()
                    }
                }
            ) {
                Icon(
                    modifier = Modifier
                        .size(20.dp),
                    imageVector = MaterialIconsArrowBackIos,
                    contentDescription = null,
                    tint = RikkaTheme.colors.onPrimary
                )

                Text(
                    text = stringResource(Res.string.nav_back)
                )
            }
        }
    )
}