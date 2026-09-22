package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.tecknobit.equinoxcompose.utilities.CompactClassComponent
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnTextStyle
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme

@Composable
@CompactClassComponent
fun CompactSyncPage(
    viewModel: HomeScreenViewModel
) {
    Scaffold(
        topBar = {
            MediumTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ShadcnTheme.current.colors.primary
                ),
                title = {
                    ShadcnText(
                        text = "Syncs",
                        style = ShadcnTextStyle.DisplayLarge
                    )
                }
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = viewModel.snackbarHostState!!
            )
        }
    ) {

    }
}