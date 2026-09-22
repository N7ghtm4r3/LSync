package com.tecknobit.lsync.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.EXPANDED_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClass.MEDIUM_CONTENT
import com.tecknobit.equinoxcompose.utilities.ResponsiveClassComponent
import com.tecknobit.lsync.ui.screens.home.presentation.HomeScreenViewModel
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnTextStyle
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme

@Composable
@ResponsiveClassComponent([EXPANDED_CONTENT, MEDIUM_CONTENT])
fun ExpandedSyncPage(
    viewModel: HomeScreenViewModel
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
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
        Row (
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = it.calculateTopPadding()
                )
        ) {
            Column (
                modifier = Modifier
                    .weight(1f)
                    .background(Color.Red)
            ) {
                Text("a")
            }

            Column (
                modifier = Modifier
                    .weight(3f)
                    .background(Color.Blue)
            ) {
                Text("a")
            }
        }
    }
}