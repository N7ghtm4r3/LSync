@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.splashscreen.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.session.screens.EquinoxNoModelScreen
import com.tecknobit.lsync.helpers.navToHomeScreen
import kotlinx.coroutines.delay
import zed.rainxch.rikkaui.components.ui.text.Text
import zed.rainxch.rikkaui.components.ui.text.TextVariant
import zed.rainxch.rikkaui.foundation.RikkaTheme
import kotlin.time.Duration.Companion.seconds

class Splashscreen : EquinoxNoModelScreen() {

    @Composable
    override fun ArrangeScreenContent() {
        LaunchedEffect(Unit) {
            delay(1.5.seconds)

            navToHomeScreen()
        }

        Column (
            modifier = Modifier
                .fillMaxSize()
                .background(RikkaTheme.colors.primary)
                .padding(
                    bottom = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column (
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "LSync",
                    variant = TextVariant.H1,
                    color = RikkaTheme.colors.onPrimary
                )
            }

            Column (
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "by Tecknobit",
                    variant = TextVariant.Small,
                    color = RikkaTheme.colors.onPrimary
                )
            }
        }
    }

    @Composable
    override fun CollectStates() {
    }

}