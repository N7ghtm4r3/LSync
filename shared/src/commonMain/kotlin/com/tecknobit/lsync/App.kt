package com.tecknobit.lsync

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tecknobit.equinoxcompose.session.screens.equinoxScreen
import com.tecknobit.equinoxcore.annotations.Attachment
import com.tecknobit.lsync.helpers.DASHBOARD_SCREEN
import com.tecknobit.lsync.helpers.HOME_SCREEN
import com.tecknobit.lsync.helpers.LSyncLocalUser
import com.tecknobit.lsync.helpers.SPLASHSCREEN
import com.tecknobit.lsync.helpers.database.DatabaseManager
import com.tecknobit.lsync.helpers.navigator
import com.tecknobit.lsync.ui.screens.dashboard.presenter.DashboardScreen
import com.tecknobit.lsync.ui.screens.home.presenter.HomeScreen
import com.tecknobit.lsync.ui.screens.splashscreen.presenter.Splashscreen
import com.tecknobit.lsync.ui.theme.LSyncTheme

val localUser = LSyncLocalUser()

@Composable
fun App() {
    LaunchedEffect(Unit) {
        DatabaseManager.createDatabase()
    }

    navigator = rememberNavController()
    LSyncTheme {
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

            composable(
                route = HOME_SCREEN
            ) {
                val homeScreen = equinoxScreen { HomeScreen() }

                homeScreen.ShowContent()
            }

            composable(
                route = DASHBOARD_SCREEN
            ) {
                val dashboardScreen = equinoxScreen { DashboardScreen() }

                dashboardScreen.ShowContent()
            }
        }
    }
}

/**
 * Method to manage correctly the back navigation from the current screen
 */
@Attachment
@Composable
@Suppress("ComposableNaming")
expect fun closeApplicationOnNavBack()