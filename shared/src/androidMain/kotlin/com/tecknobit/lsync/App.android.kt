package com.tecknobit.lsync

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcore.annotations.Attachment

/**
 * Method used to attach the platform back-navigation behavior to the application
 *
 * The Android back action finishes the activity affinity when an activity is available
 */
@Attachment
@Composable
@Suppress(names = ["ComposableNaming"])
actual fun closeApplicationOnNavBack() {
    val activity = LocalActivity.current

    activity?.let {
        BackHandler {
            activity.finishAffinity()
        }
    }
}