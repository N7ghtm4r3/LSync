package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.E2ETestScope
import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import io.github.aryapreetam.parikshan.protocol.first
import kotlin.test.Test

class HistoryFiltersE2ETest {
    @Test
    fun userCanReplaceAndClearTheDeviceSearch() = e2eTest(config = lSyncE2EConfig) {
        expectHistoryScreen()
        val firstQuery = "parikshan-search-first"
        val secondQuery = "parikshan-search-replaced"
        try {
            input(Selector.Auto("Search by device name").first(), firstQuery)
            assertValue(Selector.Text(firstQuery).first(), firstQuery)

            // Reselect the populated input by its editable text (Parikshan #24).
            input(Selector.Text(firstQuery).first(), secondQuery)
            assertValue(Selector.Text(secondQuery).first(), secondQuery)
            hideKeyboard()
            assertVisible(Selector.Text("No syncs available"))
        } finally {
            clearHistorySearch(firstQuery, secondQuery)
        }
        expectHistoryScreen()
    }

    @Test
    fun changingDeviceTypeKeepsTheDeviceSearch() = e2eTest(config = lSyncE2EConfig) {
        expectHistoryScreen()
        val query = "parikshan-type-filter"
        try {
            input(Selector.Auto("Search by device name").first(), query)
            hideKeyboard()
            for (type in listOf("Source", "Destination", "Internal", "All")) {
                click(Selector.Auto("Filter by device type"))
                click(Selector.Text(type))
                assertNotVisible(Selector.Text("Source"))
                assertValue(Selector.Text(query).first(), query)
            }
        } finally {
            resetHistoryFilter("Filter by device type")
            clearHistorySearch(query)
        }
        expectHistoryScreen()
    }

    @Test
    fun changingTimeRangeKeepsTheDeviceSearch() = e2eTest(config = lSyncE2EConfig) {
        expectHistoryScreen()
        val query = "parikshan-time-filter"
        try {
            input(Selector.Auto("Search by device name").first(), query)
            hideKeyboard()
            for (range in listOf("Today", "Last week", "Last month", "Last three month", "Last year", "All")) {
                click(Selector.Auto("Filter by time range"))
                click(Selector.Text(range))
                assertNotVisible(Selector.Text("Today"))
                assertValue(Selector.Text(query).first(), query)
            }
        } finally {
            resetHistoryFilter("Filter by time range")
            clearHistorySearch(query)
        }
        expectHistoryScreen()
    }
}

private suspend fun E2ETestScope.clearHistorySearch(vararg queries: String) {
    for (query in queries) {
        val selector = Selector.Text(query).first()
        if (hasVisibleNode(selector)) {
            input(selector, "")
            break
        }
    }
    hideKeyboard()
    assertVisible(Selector.Auto("Search by device name"))
}

private suspend fun E2ETestScope.resetHistoryFilter(label: String) {
    if (!hasVisibleNode(Selector.Text("All"))) click(Selector.Auto(label))
    click(Selector.Text("All"))
}
