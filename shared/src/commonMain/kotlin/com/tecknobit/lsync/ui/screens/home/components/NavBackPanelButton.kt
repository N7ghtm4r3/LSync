@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.tecknobit.equinoxcompose.utilities.CompactClassComponent
import com.tecknobit.equinoxcompose.utilities.ResponsiveContent
import com.tecknobit.lsync.ui.theme.icons.MaterialIconsArrowBackIos
import kotlinx.coroutines.launch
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
            IconButton(
                modifier = modifier,
                onClick = {
                    scope.launch {
                        navigator.navigateBack()
                    }
                }
            ) {
                Icon(
                    imageVector = MaterialIconsArrowBackIos,
                    contentDescription = null,
                    tint = RikkaTheme.colors.onPrimary
                )
            }
        }
    )
}