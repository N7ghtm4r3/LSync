package com.tecknobit.lsync.ui.screens.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.repositories.LSyncRepository
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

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

    fun refreshPreviousLSync(
        query: String = "",
        type: SyncType? = null
    ) {
        previousLSync.refresh(
            initialPageKey = 0
        )
    }

    private fun PaginationState<Int, LSync>.loadPreviousLSync(
        page: Int,
        query: String = "",
        type: SyncType? = null
    ) {
        viewModelScope.launch {
            // TODO: TO REMOVE 
            delay(1000.milliseconds)

            val pagedLSync = LSyncRepository.retrieveLSyncList(
                page = page,
                query = query,
                type = type
            )

            appendPage(
                items = pagedLSync.data,
                nextPageKey = pagedLSync.nextPage,
                isLastPage = pagedLSync.isLastPage
            )
        }
    }

}