@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.tecknobit.lsync.ui.screens.splashscreen.presenter

import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcompose.session.screens.EquinoxNoModelScreen
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnButton
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText

class Splashscreen : EquinoxNoModelScreen() {

    @Composable
    override fun ArrangeScreenContent() {
        ShadcnButton(
            onClick = {

            }
        ) {
            ShadcnText(
                text = "fwe"
            )
        }
    }

    @Composable
    override fun CollectStates() {
    }

}