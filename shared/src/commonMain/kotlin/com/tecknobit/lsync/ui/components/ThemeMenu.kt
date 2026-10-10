package com.tecknobit.lsync.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.session.EquinoxLocalUser.ApplicationTheme
import com.tecknobit.lsync.ui.utils.prettyName
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.theme
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.PopupAnimation
import zed.rainxch.rikkaui.components.ui.select.Select
import zed.rainxch.rikkaui.components.ui.select.SelectOption

/**
 * `themeOptions` the selectable application themes paired with their display names
 */
private val themeOptions = ApplicationTheme.entries.map { entry ->
    SelectOption(
        value = entry.name,
        label = entry.prettyName()
    )
}.toList()


/**
 * Component used to select an application theme
 *
 * @param initialValue The theme used to initialize the remembered selection
 * @param onThemeSelected The callback invoked after the local selection changes to the chosen theme
 */
@Composable
fun ThemeMenu(
    initialValue: ApplicationTheme = ApplicationTheme.Auto,
    onThemeSelected: (ApplicationTheme) -> Unit,
) {
    val selectedTheme = rememberSaveable { mutableStateOf(initialValue) }

    Select(
        selectedValue = selectedTheme.value.name,
        label = stringResource(Res.string.theme),
        onValueChange = {
            val themeValue = ApplicationTheme.valueOf(it)
            selectedTheme.value = themeValue

            onThemeSelected(themeValue)
        },
        options = themeOptions,
        animation = PopupAnimation.Fade,
        maxHeight = 300.dp,
    )
}