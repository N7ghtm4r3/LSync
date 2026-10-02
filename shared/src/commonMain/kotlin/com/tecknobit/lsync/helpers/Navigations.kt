package com.tecknobit.lsync.helpers

import androidx.navigation.NavHostController
import com.tecknobit.equinoxcompose.annotations.DestinationScreen
import com.tecknobit.lsync.ui.screens.dashboard.presenter.DashboardScreen
import com.tecknobit.lsync.ui.screens.home.presenter.HomeScreen
import com.tecknobit.lsync.ui.screens.splashscreen.presenter.Splashscreen

const val SPLASHSCREEN = "Splashscreen"

const val HOME_SCREEN = "HomeScreen"

const val DASHBOARD_SCREEN = "DashboardScreen"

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

@DestinationScreen(
    route = HOME_SCREEN,
    destination = HomeScreen::class
)
fun navToHomeScreen() {
    navigator.navigate(
        route = HOME_SCREEN
    )
}

@DestinationScreen(
    route = DASHBOARD_SCREEN,
    destination = DashboardScreen::class
)
fun navToDashboardScreen() {
    navigator.navigate(
        route = DASHBOARD_SCREEN
    )
}

fun navBack() {
    navigator.popBackStack()
}