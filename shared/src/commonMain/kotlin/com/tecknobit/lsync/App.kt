@file:OptIn(ExperimentalLocalinaApi::class)

package com.tecknobit.lsync

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tecknobit.equinoxcompose.session.screens.equinoxScreen
import com.tecknobit.equinoxcore.annotations.Attachment
import com.tecknobit.equinoxcore.helpers.LANGUAGE_KEY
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
import io.github.sudarshanmhasrup.localina.annoations.ExperimentalLocalinaApi
import io.github.sudarshanmhasrup.localina.api.LocaleUpdater
import io.github.sudarshanmhasrup.localina.api.LocalinaApp

/**
 * `localUser` the local preference holder shared by the application theme and settings
 */
val localUser = LSyncLocalUser()

/**
 * The root application content used to initialize the database, theme, and navigation graph
 */
@Composable
fun App() {
    monitorUserLocale()
    LaunchedEffect(Unit) {
        DatabaseManager.createDatabase()
    }

    navigator = rememberNavController()
    LSyncTheme {
        LocalinaApp {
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
}

/**
 * Method used to attach platform back-navigation behavior to the current application content
 */
@Attachment
@Composable
@Suppress("ComposableNaming")
expect fun closeApplicationOnNavBack()

/**
 * Method used to apply the stored language to the application locale and observe later changes
 *
 * The locale is updated when this composable enters the composition and whenever the observed language
 * preference changes
 */
@Attachment
@Composable
@Suppress("ComposableNaming")
private fun monitorUserLocale() {
    val language by localUser.observe<String>(LANGUAGE_KEY)

    LaunchedEffect(language) {
        LocaleUpdater.updateLocale(
            locale = localUser.language
        )
    }
}