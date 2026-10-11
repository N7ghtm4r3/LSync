package com.tecknobit.lsync.ui.screens.settings.presenter

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecknobit.lsync.helpers.navToSplashscreen
import com.tecknobit.lsync.localUser
import com.tecknobit.lsync.ui.components.LanguageMenu
import com.tecknobit.lsync.ui.components.Section
import com.tecknobit.lsync.ui.components.Subsection
import com.tecknobit.lsync.ui.components.ThemeMenu
import com.tecknobit.lsync.ui.theme.icons.Bolt
import com.tecknobit.lsync.ui.theme.icons.Palette
import com.tecknobit.lsync.ui.theme.icons.Preferences
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.appearance
import lsync.shared.generated.resources.close
import lsync.shared.generated.resources.delete_files_description
import lsync.shared.generated.resources.delete_files_option
import lsync.shared.generated.resources.language
import lsync.shared.generated.resources.overwrite_files_description
import lsync.shared.generated.resources.overwrite_files_option
import lsync.shared.generated.resources.session
import lsync.shared.generated.resources.settings
import lsync.shared.generated.resources.settings_description
import lsync.shared.generated.resources.sync_preferences
import lsync.shared.generated.resources.theme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.button.Button
import zed.rainxch.rikkaui.components.ui.button.ButtonSize
import zed.rainxch.rikkaui.components.ui.dialog.Dialog
import zed.rainxch.rikkaui.components.ui.dialog.DialogAnimation
import zed.rainxch.rikkaui.components.ui.dialog.DialogFooter
import zed.rainxch.rikkaui.components.ui.dialog.DialogHeader
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.components.ui.toggle.Toggle
import zed.rainxch.rikkaui.components.ui.toggle.ToggleAnimation
import zed.rainxch.rikkaui.components.ui.toggle.ToggleSize
import zed.rainxch.rikkaui.foundation.LocalTextStyle
import zed.rainxch.rikkaui.foundation.RikkaTheme

// TODO: WHEN AVAILABLE THINK TO MIGRATE TO EquinoxSheet
/**
 * Dialog used to select the application language, theme, and synchronization preferences
 *
 * Preference changes are applied immediately through the local user. Closing the dialog does not discard
 * those changes
 *
 * @param show The visibility state, set to `false` when the dialog is dismissed
 */
@Composable
fun SettingsDialog(
    show: MutableState<Boolean>,
) {
    val scrollState = rememberScrollState()

    Dialog(
        modifier = Modifier
            .padding(
                horizontal = 16.dp
            )
            .verticalScroll(
                state = scrollState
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
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SessionSection()

            AppearanceSection()

            SyncSection()
        }

        DialogFooter {
            Column(
                modifier = Modifier
                    .weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Button(
                    onClick = { show.value = false },
                    size = ButtonSize.Lg
                ) {
                    Text(
                        text = stringResource(Res.string.close)
                    )
                }
            }
        }
    }
}

/**
 * Section used to display the application language setting
 *
 * @since 1.0.0
 */
@Composable
private fun SessionSection() {
    Section(
        icon = Bolt,
        title = Res.string.session,
        titleVariant = TextVariant.Large
    ) {
        LanguageSubsection()
    }
}

/**
 * Subsection used to select and persist the local application language
 *
 * @since 1.0.0
 */
@Composable
private fun LanguageSubsection() {
    Subsection(
        title = Res.string.language
    ) {
        LanguageMenu(
            initialValue = localUser.language,
            onLanguageSelected = { language ->
                localUser.initLanguage(
                    language = language
                )

                navToSplashscreen()
            }
        )
    }
}

/**
 * Section used to display application appearance settings
 */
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

/**
 * Subsection used to select and apply the local application theme
 */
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

/**
 * Section used to display controls for overwriting destination files and removing stale files
 */
@Composable
private fun SyncSection() {
    Section(
        icon = Preferences,
        title = Res.string.sync_preferences,
        titleVariant = TextVariant.Large
    ) {
        OverwriteFilesOption()

        DeleteFilesOption()
    }
}

/**
 * Option used to update and persist whether existing destination files may be overwritten
 *
 * @since 1.0.0
 */
@Composable
private fun OverwriteFilesOption() {
    ToggleOption(
        title = Res.string.overwrite_files_option,
        description = Res.string.overwrite_files_description,
        initialToggleValue = localUser.overwriteFiles,
        onToggle = { enabled ->
            localUser.initOverwriteFiles(
                overwriteFiles = enabled
            )
        }
    )
}

/**
 * Option used to update and persist whether stale destination files may be removed
 *
 * @since 1.0.0
 */
@Composable
private fun DeleteFilesOption() {
    ToggleOption(
        title = Res.string.delete_files_option,
        description = Res.string.delete_files_description,
        initialToggleValue = localUser.deleteStaleFiles,
        onToggle = { enabled ->
            localUser.initDeleteStaleFiles(
                deleteStaleFiles = enabled
            )
        }
    )
}

/**
 * Component used to display a described preference with a toggle
 *
 * The initial value is remembered across recompositions and saved-state restoration. User changes update
 * the displayed value before invoking the callback
 *
 * @param title The resource used for the preference title
 * @param description The resource used for the preference description
 * @param initialToggleValue Whether the toggle is initially enabled
 * @param onToggle The callback invoked with the new enabled state
 *
 * @since 1.0.0
 */
@Composable
private fun ToggleOption(
    title: StringResource,
    description: StringResource,
    initialToggleValue: Boolean = false,
    onToggle: (Boolean) -> Unit
) {
    Subsection(
        title = title
    ) {
        var enabled by rememberSaveable { mutableStateOf(initialToggleValue) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = RikkaTheme.colors.border,
                    shape = RikkaTheme.shapes.md
                )
                .padding(
                    all = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(3f)
            ) {
                Text(
                    text = stringResource(description),
                    variant = TextVariant.Small,
                    maxLines = 1,
                    style = LocalTextStyle.current.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Toggle(
                    checked = enabled,
                    onCheckedChange = {
                        enabled = it

                        onToggle(it)
                    },
                    animation = ToggleAnimation.Tween,
                    size = ToggleSize.Sm
                )
            }
        }
    }
}