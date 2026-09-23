package com.tecknobit.lsync.ui.screens.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.ui.screens.home.data.LSync
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

class HomeScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    val previousLSync = PaginationState(
        initialPageKey = PaginatedResponse.DEFAULT_PAGE,
        onRequestPage = { page ->
            loadPreviousLSync(
                page = page
            )
        }
    )

    private fun PaginationState<Int, LSync>.loadPreviousLSync(
        page: Int
    ) {
        viewModelScope.launch {
            delay(1.5.seconds)

            // TODO: RETRIEVE FROM DB
            appendPage(
                items = List(Random.nextInt(100)) {
                    LSync(
                        test = "gg $it"
                    )
                },
                nextPageKey = page + 1,
                isLastPage = Random.nextBoolean()
            )
        }
    }

}