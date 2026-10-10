package com.tecknobit.lsync

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import lsync.desktopapp.generated.resources.Res
import lsync.desktopapp.generated.resources.lsync_icon
import org.jetbrains.compose.resources.painterResource

/**
 * Method used to launch the desktop application in a maximized window
 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LSync",
        icon = painterResource(Res.drawable.lsync_icon),
        state = WindowState(
            placement = WindowPlacement.Maximized
        )
    ) {
        App()
    }
}
