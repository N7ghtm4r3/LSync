package com.tecknobit.lsync.helpers

import androidx.navigation.NavHostController
import com.tecknobit.equinoxcompose.annotations.DestinationScreen
import com.tecknobit.lsync.ui.screens.splashscreen.presenter.Splashscreen

const val SPLASHSCREEN = "Splashscreen"

lateinit var navigator: NavHostController

@DestinationScreen(
    route = SPLASHSCREEN,
    destination = Splashscreen::class
)
fun navToSplashscreen() {
    navigator.navigate(
        route = SPLASHSCREEN
    )
}