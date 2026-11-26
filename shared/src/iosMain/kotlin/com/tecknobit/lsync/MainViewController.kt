package com.tecknobit.lsync

import androidx.compose.ui.window.ComposeUIViewController

/**
 * Method used to create the iOS controller hosting the application content
 *
 * @return the application host controller as [platform.UIKit.UIViewController]
 */
fun MainViewController() = ComposeUIViewController { App() }