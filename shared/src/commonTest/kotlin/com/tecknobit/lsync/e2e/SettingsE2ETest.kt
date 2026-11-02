package com.tecknobit.lsync.e2e

import com.tecknobit.equinoxcore.helpers.InputsValidator.Companion.SUPPORTED_LANGUAGES
import io.github.aryapreetam.parikshan.E2ETestScope
import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import io.github.aryapreetam.parikshan.protocol.first
import io.github.aryapreetam.parikshan.protocol.last
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsE2ETest {
    @Test
    fun userCanInspectSettingsAndReturnToHistory() = e2eTest(config = lSyncE2EConfig) {
        withSettingsCleanup(action = {
            openSettings()
            assertVisible(Selector.Text("Language"))
            assertVisible(Selector.Text("Appearance"))
            assertVisible(Selector.Text("Sync preferences"))
            assertVisible(Selector.Text("Overwrite files"))
            assertVisible(Selector.Text("Delete stale files"))
        }, cleanup = {
            if (hasVisibleNode(Selector.Text("Close"))) closeSettings()
        })
        expectHistoryScreen()
    }

    @Test
    fun userCanChangeLanguageAndKeepItWhenReopeningSettings() = e2eTest(config = lSyncE2EConfig) {
        val languages = SUPPORTED_LANGUAGES.values.toSet()
        var languageMayHaveChanged = false
        withSettingsCleanup(action = {
            openSettings()
            assertEquals("English", selectedOption(languages), "Run UI journeys with an English locale and isolated preferences")
            click(Selector.Text("English").first())
            languageMayHaveChanged = true
            click(Selector.Text("Italiano").last())

            // Changing language now reloads the app through the splash screen.
            openSettings(italian = true)
            assertEquals("Italiano", selectedOption(languages))
            closeSettings(italian = true)
            openSettings(italian = true)
            assertEquals("Italiano", selectedOption(languages))
        }, cleanup = {
            if (languageMayHaveChanged) {
                if (!hasVisibleNode(Selector.Text("Close")) && !hasVisibleNode(Selector.Text("Chiudi"))) {
                    openSettings(italian = hasVisibleNode(Selector.Auto("Impostazioni")))
                }
                val options = visibleOptions(languages)
                if (options.size == 1) click(Selector.Text(options.single()).first())
                click(Selector.Text("English").last())
                expectHistoryScreen()
            } else if (hasVisibleNode(Selector.Text("Close"))) {
                closeSettings()
            }
        })
    }

    @Test
    fun userCanChangeThemeAndKeepItWhenReopeningSettings() = e2eTest(config = lSyncE2EConfig) {
        verifySelectionSurvivesReopening(setOf("Auto", "Dark", "Light"), "Dark", "Light")
    }
}

private suspend fun E2ETestScope.openSettings(italian: Boolean = false) {
    assertVisible(Selector.Text(if (italian) "Sincronizzazioni" else "Syncs"))
    click(Selector.Auto(if (italian) "Impostazioni" else "Settings"))
    assertVisible(Selector.Text(if (italian) "Sessione" else "Session"))
    assertVisible(Selector.Text(if (italian) "Chiudi" else "Close"))
}

private suspend fun E2ETestScope.closeSettings(italian: Boolean = false) {
    click(Selector.Text(if (italian) "Chiudi" else "Close"))
    assertNotVisible(Selector.Text(if (italian) "Preferenze di sincronizzazione" else "Sync preferences"))
}

private suspend fun E2ETestScope.selectedOption(labels: Set<String>): String {
    val options = visibleOptions(labels)
    assertEquals(1, options.size, "The settings control must expose exactly one selected option from $labels; visible: $options")
    return options.single()
}

private suspend fun E2ETestScope.visibleOptions(labels: Set<String>): List<String> =
    labels.filter { hasVisibleNode(Selector.Text(it).first()) }

private suspend fun E2ETestScope.verifySelectionSurvivesReopening(
    labels: Set<String>,
    firstChoice: String,
    secondChoice: String,
) {
    var original: String? = null
    withSettingsCleanup(action = {
        openSettings()
        val selected = selectedOption(labels)
        original = selected
        val replacement = if (selected == firstChoice) secondChoice else firstChoice
        click(Selector.Text(selected).first())
        click(Selector.Text(replacement).last())
        assertVisible(Selector.Text(replacement))
        assertEquals(replacement, selectedOption(labels))

        closeSettings()
        openSettings()

        assertEquals(replacement, selectedOption(labels), "Settings must restore the selected option after reopening")
    }, cleanup = {
        if (original != null && !hasVisibleNode(Selector.Text("Close"))) openSettings()
        try {
            original?.let { initial ->
                val options = visibleOptions(labels)
                if (options.size == 1) click(Selector.Text(options.single()).first())
                click(Selector.Text(initial).last())
                assertVisible(Selector.Text(initial))
            }
        } finally {
            if (hasVisibleNode(Selector.Text("Close"))) closeSettings()
        }
    })
}

private suspend fun withSettingsCleanup(action: suspend () -> Unit, cleanup: suspend () -> Unit) {
    var failure: Throwable? = null
    try {
        action()
    } catch (error: Throwable) {
        failure = error
        throw error
    } finally {
        try {
            cleanup()
        } catch (cleanupError: Throwable) {
            val originalFailure = failure
            if (originalFailure == null) throw cleanupError
            originalFailure.addSuppressed(cleanupError)
        }
    }
}
