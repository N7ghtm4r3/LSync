package com.tecknobit.lsync.ui.screens.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.models.LSyncHistoryRecord
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.TimeRange
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.home.filters.PreviousLSyncFilters
import io.github.ahmad_hamwi.compose.pagination.PaginationState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class HomeScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    private val _selectedSyncId = MutableStateFlow<String?>(
        value = null
    )
    val selectedSyncId = _selectedSyncId.asStateFlow()

    val historyFilters = PreviousLSyncFilters()

    val lSyncHistory = PaginationState(
        initialPageKey = PaginatedResponse.DEFAULT_PAGE,
        onRequestPage = { page ->
            loadHistory(
                page = page
            )
        }
    )

    fun refreshHistory(
        query: String? = null,
        type: SyncType? = null,
        timeRange: TimeRange? = null
    ) {
        val filtersUpdated = historyFilters.updateFilters(
            query = query,
            type = type,
            timeRange = timeRange
        )

        if (!filtersUpdated)
            return

        lSyncHistory.refresh(
            initialPageKey = 0
        )
    }

    private fun PaginationState<Int, LSyncHistoryRecord>.loadHistory(
        page: Int
    ) {
        viewModelScope.launch {
            // TODO: TO REMOVE 
            delay(1000.milliseconds)

            val pagedLSync = LSyncRepository.retrieveLSyncHistory(
                page = page,
                query = historyFilters.query,
                type = historyFilters.type,
                timeRange = historyFilters.timeRange
            )

            appendPage(
                items = pagedLSync.data,
                nextPageKey = pagedLSync.nextPage,
                isLastPage = pagedLSync.isLastPage
            )
        }
    }

    fun selectSynchronization(
        selectedSyncId: String?,
        onSelect: (() -> Unit)? = null
    ) {
        _selectedSyncId.value = selectedSyncId

        onSelect?.invoke()
    }

}