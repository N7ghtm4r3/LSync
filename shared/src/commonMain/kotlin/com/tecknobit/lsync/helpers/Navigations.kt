package com.tecknobit.lsync.helpers

import androidx.navigation.NavHostController
import com.tecknobit.equinoxcompose.annotations.DestinationScreen
import com.tecknobit.lsync.ui.screens.dashboard.presenter.DashboardScreen
import com.tecknobit.lsync.ui.screens.home.presenter.HomeScreen
import com.tecknobit.lsync.ui.screens.splashscreen.presenter.Splashscreen

/**
 * `SPLASHSCREEN` the navigation route of the splash screen
 */
const val SPLASHSCREEN = "Splashscreen"

/**
 * `HOME_SCREEN` the navigation route of the synchronization history screen
 */
const val HOME_SCREEN = "HomeScreen"

/**
 * `DASHBOARD_SCREEN` the navigation route of the new synchronization screen
 */
const val DASHBOARD_SCREEN = "DashboardScreen"

/**
 * `navigator` the application navigation controller initialized by [com.tecknobit.lsync.App]
 */
lateinit var navigator: NavHostController

/**
 * Method used to navigate to the splash screen
 */
@DestinationScreen(
    route = SPLASHSCREEN,
    destination = Splashscreen::class
)
fun navToSplashscreen() {
    navigator.navigate(
        route = SPLASHSCREEN
    )
}

/**
 * Method used to navigate to the synchronization history screen
 */
@DestinationScreen(
    route = HOME_SCREEN,
    destination = HomeScreen::class
)
fun navToHomeScreen() {
    navigator.navigate(
        route = HOME_SCREEN
    )
}

/**
 * Method used to navigate to the new synchronization screen
 */
@DestinationScreen(
    route = DASHBOARD_SCREEN,
    destination = DashboardScreen::class
)
fun navToDashboardScreen() {
    navigator.navigate(
        route = DASHBOARD_SCREEN
    )
}

/**
 * Method used to pop the current entry from the application navigation back stack
 */
fun navBack() {
    navigator.popBackStack()
}