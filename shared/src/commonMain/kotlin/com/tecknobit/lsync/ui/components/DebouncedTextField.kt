@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.components

import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import zed.rainxch.rikkaui.components.ui.icon.RikkaIcons
import zed.rainxch.rikkaui.components.ui.input.Input
import zed.rainxch.rikkaui.components.ui.input.InputAnimation
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DebouncedTextField(
    modifier: Modifier = Modifier,
    value: MutableState<String>,
    label: String = "",
    placeholder: String = "",
    onDebounce: (String) -> Unit,
    delay: Duration = 500.milliseconds
) {
    var skipFirstExecution by remember { mutableStateOf(true) }
    LaunchedEffect(value.value) {
        if(skipFirstExecution)
            skipFirstExecution = false
        else {
            delay(delay)

            onDebounce(value.value)
        }
    }

    Input(
        modifier = modifier,
        animation = InputAnimation.Color,
        leadingIcon = RikkaIcons.Search,
        singleLine = true,
        value = value.value,
        onValueChange = { value.value = it },
        label = label,
        placeholder = placeholder
    )
}