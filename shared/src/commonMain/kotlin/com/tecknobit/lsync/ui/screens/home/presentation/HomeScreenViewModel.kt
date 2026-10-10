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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The **HomeScreenViewModel** class is the support class used to manage paginated synchronization history,
 * filters, and selection
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @see EquinoxViewModel
 */
class HomeScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    /**
     * `_selectedSyncId` the mutable state used to track the selected synchronization identifier
     */
    private val _selectedSyncId = MutableStateFlow<String?>(
        value = null
    )
    /**
     * `selectedSyncId` the read-only flow exposing the selected synchronization identifier, or `null` when
     * none is selected
     */
    val selectedSyncId = _selectedSyncId.asStateFlow()

    /**
     * `historyFilters` the filters applied to synchronization history requests
     */
    val historyFilters = PreviousLSyncFilters()

    /**
     * `lSyncHistory` the paginated synchronization history loaded using the current filters
     */
    val lSyncHistory = PaginationState(
        initialPageKey = PaginatedResponse.DEFAULT_PAGE,
        onRequestPage = { page ->
            loadHistory(
                page = page
            )
        }
    )

    /**
     * Method used to apply supplied filters and refresh history from the first page when a filter changes
     *
     * @param query The device-name query, or `null` to preserve the current query
     * @param type The synchronization role, or `null` to preserve the current role
     * @param timeRange The time window, or `null` to preserve the current window
     */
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

    /**
     * Method used to load a history page asynchronously and append its pagination metadata
     *
     * @receiver The pagination state receiving the loaded page
     * @param page The zero-based page index to retrieve
     */
    private fun PaginationState<Int, LSyncHistoryRecord>.loadHistory(
        page: Int
    ) {
        viewModelScope.launch {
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

    /**
     * Method used to update the selected synchronization and notify the caller
     *
     * @param selectedSyncId The synchronization identifier to select, or `null` to clear the selection
     * @param onSelect The optional callback invoked immediately after the selection state is updated
     */
    fun selectSynchronization(
        selectedSyncId: String?,
        onSelect: (() -> Unit)? = null
    ) {
        _selectedSyncId.value = selectedSyncId

        onSelect?.invoke()
    }

}