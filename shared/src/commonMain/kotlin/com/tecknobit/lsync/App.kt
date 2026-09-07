package com.tecknobit.lsync

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tecknobit.equinoxcompose.session.screens.equinoxScreen
import com.tecknobit.lsync.helpers.SPLASHSCREEN
import com.tecknobit.lsync.helpers.navigator
import com.tecknobit.lsync.ui.screens.splashscreen.presenter.Splashscreen
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme

@Composable
fun App() {
    navigator = rememberNavController()

    ShadcnTheme {
        NavHost(
            navController = navigator,
            startDestination = SPLASHSCREEN
        ) {
            composable(
                route = SPLASHSCREEN
            ) {
                val splashscreen = equinoxScreen { Splashscreen() }

                splashscreen.ShowContent()
            }
        }
    }
}