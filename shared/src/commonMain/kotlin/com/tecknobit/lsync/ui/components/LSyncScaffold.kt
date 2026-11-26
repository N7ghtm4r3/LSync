package com.tecknobit.lsync.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.tecknobit.lsync.helpers.navBack
import com.tecknobit.lsync.ui.screens.settings.presenter.SettingsDialog
import com.tecknobit.lsync.ui.theme.icons.MaterialIconsArrowBackIos
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.nav_back
import lsync.shared.generated.resources.settings
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.icon.RikkaIcons
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme

/**
 * Custom [Scaffold] used to display the screen title, navigation action, settings dialog, and content
 *
 * @param title The resource used for the screen title
 * @param canGoBack Whether to display the back-navigation action
 * @param onNavBack The callback invoked by the back action, defaulting to the application back-stack pop
 * @param content The screen content receiving the scaffold padding values
 */
@Composable
fun LSyncScaffold(
    title: StringResource,
    canGoBack: Boolean = true,
    onNavBack: () -> Unit = { navBack() },
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = RikkaTheme.colors.background,
        topBar = {
            MediumTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RikkaTheme.colors.primary
                ),
                navigationIcon = {
                    AnimatedVisibility(
                        visible = canGoBack
                    ) {
                        IconButton(
                            onClick = onNavBack
                        ) {
                            Icon(
                                imageVector = MaterialIconsArrowBackIos,
                                contentDescription = stringResource(Res.string.nav_back),
                                tint = RikkaTheme.colors.onPrimary
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = stringResource(title),
                        variant = TextVariant.H2,
                        color = RikkaTheme.colors.onPrimary
                    )
                },
                actions = {
                    val openSettings = rememberSaveable { mutableStateOf(false) }

                    IconButton(
                        onClick = {
                            openSettings.value = true
                        }
                    ) {
                        Icon(
                            imageVector = RikkaIcons.Settings,
                            contentDescription = stringResource(Res.string.settings),
                            tint = RikkaTheme.colors.onPrimary
                        )
                    }

                    SettingsDialog(
                        show = openSettings
                    )
                }
            )
        },
        content = content
    )
}