package com.tecknobit.lsync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

/**
 * The `MainActivity` class is useful to host the Android application content
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @see ComponentActivity
 */
class MainActivity : ComponentActivity() {
    /**
     * Method used to initialize edge-to-edge rendering and display the application content
     *
     * @param savedInstanceState The previously saved activity state, or `null` for a new instance
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}

/**
 * Preview used to display the Android application content
 */
@Preview
@Composable
fun AppAndroidPreview() {
    App()
}