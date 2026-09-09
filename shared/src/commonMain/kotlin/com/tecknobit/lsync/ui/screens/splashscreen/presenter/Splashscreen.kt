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
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnTextStyle
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

class Splashscreen : EquinoxNoModelScreen() {

    @Composable
    override fun ArrangeScreenContent() {
        val colors = ShadcnTheme.current.colors
        LaunchedEffect(Unit) {
            delay(2.seconds)

            navToHomeScreen()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.primary)
                .padding(
                    vertical = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom
            ) {
                ShadcnText(
                    text = "LSync",
                    style = ShadcnTextStyle.DisplayMedium,
                    // color = colors.onPrimary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom
            ) {
                ShadcnText(
                    text = "by Tecknobit",
                    style = ShadcnTextStyle.LabelSmall
                )
            }
        }
    }

    @Composable
    override fun CollectStates() {
    }

}