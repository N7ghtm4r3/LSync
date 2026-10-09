package com.tecknobit.lsync.ui.screens.settings.presenter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.lsync.localUser
import com.tecknobit.lsync.ui.components.Section
import com.tecknobit.lsync.ui.components.Subsection
import com.tecknobit.lsync.ui.components.ThemeMenu
import com.tecknobit.lsync.ui.theme.icons.Palette
import com.tecknobit.lsync.ui.theme.icons.Preferences
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.appearance
import lsync.shared.generated.resources.settings
import lsync.shared.generated.resources.settings_description
import lsync.shared.generated.resources.sync_preferences
import lsync.shared.generated.resources.theme
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.button.ButtonSize
import zed.rainxch.rikkaui.components.ui.dialog.Dialog
import zed.rainxch.rikkaui.components.ui.dialog.DialogAnimation
import zed.rainxch.rikkaui.components.ui.dialog.DialogHeader
import zed.rainxch.rikkaui.components.ui.icon.RikkaIcons
import zed.rainxch.rikkaui.components.ui.text.TextVariant

// TODO: WHEN AVAILABLE THINK TO MIGRATE TO EquinoxSheet
@Composable
fun SettingsDialog(
    show: MutableState<Boolean>,
) {
    val scrollState = rememberScrollState()

    Dialog(
        modifier = Modifier
            .padding(
                horizontal = 16.dp
            ),
        open = show.value,
        onDismiss = { show.value = false },
        animation = DialogAnimation.FadeScale,
        maxWidth = 750.dp
    ) {
        DialogHeader(
            title = stringResource(Res.string.settings),
            description = stringResource(Res.string.settings_description),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(
                    state = scrollState
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppearanceSection()

            SyncSection()
        }
    }
}

@Composable
private fun AppearanceSection() {
    Section(
        icon = Palette,
        title = Res.string.appearance,
        titleVariant = TextVariant.Large
    ) {
        ThemeSubsection()
    }
}

@Composable
private fun ThemeSubsection() {
    Subsection(
        title = Res.string.theme
    ) {
        ThemeMenu(
            initialValue = localUser.theme,
            onThemeSelected = { theme ->
                localUser.initTheme(
                    theme = theme
                )
            }
        )
    }
}

@Composable
private fun SyncSection() {
    Section(
        icon = Preferences,
        title = Res.string.sync_preferences,
        titleVariant = TextVariant.Large
    ) {
        Button(
            size = ButtonSize.Icon,
            onClick = {

            }
        ) {
            Icon(
                imageVector = RikkaIcons.Sun,
                contentDescription = ""
            )
        }
    }
}