package com.tecknobit.lsync.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecknobit.equinoxcompose.resources.Res
import com.tecknobit.equinoxcompose.resources.loading_data
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.rikkaui.foundation.RikkaTheme

/**
 * Component used to display a circular indicator and loading label while the first page is requested
 *
 * @param modifier The modifier to apply to the component
 */
@Composable
fun FirstPageProgressIndicator(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(85.dp),
            strokeWidth = 8.dp,
            color = RikkaTheme.colors.primary
        )
        Text(
            modifier = Modifier
                .padding(
                    top = 10.dp
                ),
            text = stringResource(Res.string.loading_data),
            fontSize = 14.sp,
            color = RikkaTheme.colors.primary
        )
    }
}

/**
 * Component used to display a linear indicator while another page is requested
 *
 * @param modifier The modifier to apply to the component
 */
@Composable
@NonRestartableComposable
fun NewPageProgressIndicator(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LinearProgressIndicator(
            color = RikkaTheme.colors.primary
        )
    }
}