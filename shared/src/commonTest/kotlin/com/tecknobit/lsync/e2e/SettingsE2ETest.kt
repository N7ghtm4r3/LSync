package com.tecknobit.lsync.e2e

import com.tecknobit.equinoxcore.helpers.InputsValidator.Companion.SUPPORTED_LANGUAGES
import io.github.aryapreetam.parikshan.E2ETestScope
import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import io.github.aryapreetam.parikshan.protocol.last
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsE2ETest {
    @Test
    fun userCanInspectSettingsAndReturnToHistory() = e2eTest(config = lSyncE2EConfig) {
        openSettings()
        try {
            assertVisible(Selector.Text("Language"))
            assertVisible(Selector.Text("Appearance"))
            assertVisible(Selector.Text("Sync preferences"))
            assertVisible(Selector.Text("Overwrite files"))
            assertVisible(Selector.Text("Delete stale files"))
        } finally {
            closeSettings()
        }
        expectHistoryScreen()
    }

    @Test
    fun userCanChangeLanguageAndKeepItWhenReopeningSettings() = e2eTest(config = lSyncE2EConfig) {
        verifySelectionSurvivesReopening(SUPPORTED_LANGUAGES.values.toSet(), "English", "Italiano")
    }

    @Test
    fun userCanChangeThemeAndKeepItWhenReopeningSettings() = e2eTest(config = lSyncE2EConfig) {
        verifySelectionSurvivesReopening(setOf("Auto", "Dark", "Light"), "Dark", "Light")
    }
}

private suspend fun E2ETestScope.openSettings() {
    expectHistoryScreen()
    click(Selector.Auto("Settings"))
    assertVisible(Selector.Text("Session"))
    assertVisible(Selector.Text("Close"))
}

private suspend fun E2ETestScope.closeSettings() {
    click(Selector.Text("Close"))
    assertNotVisible(Selector.Text("Sync preferences"))
}

private suspend fun E2ETestScope.selectedOption(labels: Set<String>): String =
    getTree().filter { it.visible }.mapNotNull { node ->
        node.text?.takeIf { it.startsWith("Theme ") }?.removePrefix("Theme ")?.takeIf { it in labels }
    }.distinct().single()

private suspend fun E2ETestScope.verifySelectionSurvivesReopening(
    labels: Set<String>,
    firstChoice: String,
    secondChoice: String,
) {
    openSettings()
    val original = selectedOption(labels)
    val replacement = if (original == firstChoice) secondChoice else firstChoice
    try {
        click(Selector.Text(original))
        click(Selector.Text(replacement))
        assertVisible(Selector.Text("Theme $replacement"))
        assertEquals(replacement, selectedOption(labels))

        closeSettings()
        openSettings()

        assertEquals(replacement, selectedOption(labels), "Settings must restore the selected option after reopening")
    } finally {
        if (!hasVisibleNode(Selector.Text("Close"))) openSettings()
        try {
            val current = selectedOption(labels)
            val visibleOptions = getTree().filter { it.visible && it.text in labels }
                .mapNotNull { it.text }.distinct()
            if (visibleOptions.size == 1) click(Selector.Text(current))
            click(Selector.Text(original).last())
            assertVisible(Selector.Text("Theme $original"))
        } finally {
            closeSettings()
        }
    }
}
