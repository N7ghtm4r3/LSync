package com.tecknobit.lsync.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcore.helpers.InputsValidator.Companion.DEFAULT_LANGUAGE
import com.tecknobit.equinoxcore.helpers.InputsValidator.Companion.SUPPORTED_LANGUAGES
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.theme
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.components.ui.PopupAnimation
import zed.rainxch.rikkaui.components.ui.select.Select
import zed.rainxch.rikkaui.components.ui.select.SelectOption

/**
 * `languageOptions` the supported language codes and display names offered by the selector
 *
 * @since 1.0.0
 */
private val languageOptions = SUPPORTED_LANGUAGES.map {
    SelectOption(
        value = it.key,
        label = it.value
    )
}


/**
 * Custom language selector used to choose a supported language code
 *
 * The initial selection is remembered across recompositions and saved-state restoration. The selected
 * code is passed to the callback after each user selection
 *
 * @param initialValue The language code used to initialize the selection
 * @param onLanguageSelected The callback invoked with the newly selected language code
 *
 * @since 1.0.0
 */
@Composable
fun LanguageMenu(
    initialValue: String = DEFAULT_LANGUAGE,
    onLanguageSelected: (String) -> Unit,
) {
    val selectedLanguage = rememberSaveable { mutableStateOf(initialValue) }

    Select(
        selectedValue = selectedLanguage.value,
        label = stringResource(Res.string.theme),
        onValueChange = {
            selectedLanguage.value = it

            onLanguageSelected(it)
        },
        options = languageOptions,
        animation = PopupAnimation.Fade,
        maxHeight = 300.dp,
    )
}