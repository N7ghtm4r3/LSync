package com.tecknobit.lsync.ui.screens.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFilters
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class HomeScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    val previousLSyncFilters = PreviousLSyncFilters()

    val previousLSync = PaginationState(
        initialPageKey = PaginatedResponse.DEFAULT_PAGE,
        onRequestPage = { page ->
            loadPreviousLSync(
                page = page
            )
        }
    )

    fun refreshPreviousLSync(
        query: String? = null,
        type: SyncType? = null,
        timeRange: TimeRange? = null
    ) {
        val filtersUpdated = previousLSyncFilters.updateFilters(
            query = query,
            type = type,
            timeRange = timeRange
        )

        if (!filtersUpdated)
            return

        previousLSync.refresh(
            initialPageKey = 0
        )
    }

    private fun PaginationState<Int, LSync>.loadPreviousLSync(
        page: Int
    ) {
        viewModelScope.launch {
            // TODO: TO REMOVE 
            delay(1000.milliseconds)

            val pagedLSync = LSyncRepository.retrieveLSyncList(
                page = page,
                query = previousLSyncFilters.query,
                type = previousLSyncFilters.type,
                timeRange = previousLSyncFilters.timeRange
            )

            appendPage(
                items = pagedLSync.data,
                nextPageKey = pagedLSync.nextPage,
                isLastPage = pagedLSync.isLastPage
            )
        }
    }

}