package com.tecknobit.lsync.integration

import com.tecknobit.equinoxcompose.session.EquinoxLocalUser.ApplicationTheme
import com.tecknobit.equinoxcore.helpers.THEME_KEY
import com.tecknobit.kmprefs.KMPrefs
import com.tecknobit.lsycn.LSyncConfig
import com.tecknobit.lsync.constants.DELETE_STALE_FILES_KEY
import com.tecknobit.lsync.constants.OVERWRITE_FILES_KEY
import com.tecknobit.lsync.helpers.LSyncLocalUser
import com.tecknobit.lsync.localUser
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

abstract class SyncPreferencesIntegrationScenarios {
    protected fun applyDarkThemeToTheCurrentLocalUser() = verifyCurrentTheme(ApplicationTheme.Dark)

    protected fun applyLightThemeToTheCurrentLocalUser() = verifyCurrentTheme(ApplicationTheme.Light)

    private fun verifyCurrentTheme(theme: ApplicationTheme) = runTest(timeout = 30.seconds) {
        withStoredTheme { preferences ->
            val user = LSyncLocalUser()
            user.initTheme(theme)

            assertEquals(theme, preferences.retrieve<ApplicationTheme>(THEME_KEY), "The selected theme must be persisted")
            assertEquals(theme, user.theme, "The current user must expose the selected theme, not Auto")
        }
    }

    protected fun restoreSavedThemeInANewLocalUser() = runTest(timeout = 30.seconds) {
        withStoredTheme {
            for (theme in listOf(ApplicationTheme.Dark, ApplicationTheme.Light)) {
                LSyncLocalUser().initTheme(theme)
                assertEquals(theme, LSyncLocalUser().theme, "A new user must restore the stored theme")
            }
        }
    }

    private inline fun withStoredTheme(verify: (KMPrefs) -> Unit) {
        val preferences = KMPrefs(LSyncConfig.LOCAL_STORAGE_PATH)
        val previousTheme = preferences.retrieve<ApplicationTheme>(THEME_KEY)
        try {
            verify(preferences)
        } finally {
            preferences.store(THEME_KEY, previousTheme)
        }
    }

    protected fun restorePreferencesAfterFailedVerification() = runTest(timeout = 30.seconds) {
        val preferences = KMPrefs(LSyncConfig.LOCAL_STORAGE_PATH)
        val previousOverwrite = localUser.overwriteFiles
        val previousDelete = localUser.deleteStaleFiles
        val storedOverwrite = preferences.retrieve<Boolean>(OVERWRITE_FILES_KEY)
        val storedDelete = preferences.retrieve<Boolean>(DELETE_STALE_FILES_KEY)
        val failure = IllegalStateException("Fixture verification failed")

        val observed = assertFailsWith<IllegalStateException> {
            withSyncPreferences(!previousOverwrite, !previousDelete) {
                throw failure
            }
        }

        assertEquals(failure, observed)
        assertEquals(previousOverwrite, localUser.overwriteFiles)
        assertEquals(previousDelete, localUser.deleteStaleFiles)
        assertEquals(storedOverwrite, preferences.retrieve<Boolean>(OVERWRITE_FILES_KEY))
        assertEquals(storedDelete, preferences.retrieve<Boolean>(DELETE_STALE_FILES_KEY))
    }
    protected fun useDisabledDefaultsWhenNoSyncPreferencesAreStored() = runTest(timeout = 30.seconds) {
        val fixture = SyncPreferencesFixture()
        try {
            fixture.clearStoredPreferences()
            val user = LSyncLocalUser()

            assertFalse(user.overwriteFiles)
            assertFalse(user.deleteStaleFiles)
            val preferences = KMPrefs(LSyncConfig.LOCAL_STORAGE_PATH)
            assertFalse(preferences.hasKey(OVERWRITE_FILES_KEY))
            assertFalse(preferences.hasKey(DELETE_STALE_FILES_KEY))
        } finally {
            fixture.close()
        }
    }

    protected fun restoreEnabledSyncPreferencesWhenReinitialized() = runTest(timeout = 30.seconds) {
        withSyncPreferences(overwrite = true, deleteStale = true) {
            localUser.updateDynamicAccountData(JsonObject(emptyMap()))

            assertTrue(localUser.overwriteFiles)
            assertTrue(localUser.deleteStaleFiles)
        }
    }

    protected fun persistOverwriteWithoutChangingDeletionPreference() = runTest(timeout = 30.seconds) {
        withSyncPreferences(overwrite = false, deleteStale = true) {
            localUser.initOverwriteFiles(true)
            localUser.updateDynamicAccountData(JsonObject(emptyMap()))
            assertTrue(localUser.overwriteFiles)
            assertTrue(localUser.deleteStaleFiles)

            localUser.initOverwriteFiles(false)
            localUser.updateDynamicAccountData(JsonObject(emptyMap()))
            assertFalse(localUser.overwriteFiles)
            assertTrue(localUser.deleteStaleFiles)
        }
    }

    protected fun persistDeletionWithoutChangingOverwritePreference() = runTest(timeout = 30.seconds) {
        withSyncPreferences(overwrite = true, deleteStale = false) {
            localUser.initDeleteStaleFiles(true)
            localUser.updateDynamicAccountData(JsonObject(emptyMap()))
            assertTrue(localUser.overwriteFiles)
            assertTrue(localUser.deleteStaleFiles)

            localUser.initDeleteStaleFiles(false)
            localUser.updateDynamicAccountData(JsonObject(emptyMap()))
            assertTrue(localUser.overwriteFiles)
            assertFalse(localUser.deleteStaleFiles)
        }
    }

    protected fun restoreEnabledSyncPreferencesInANewLocalUser() = runTest(timeout = 30.seconds) {
        withSyncPreferences(overwrite = true, deleteStale = true) {
            val restored = LSyncLocalUser()

            assertTrue(restored.overwriteFiles, "A newly created local user must restore the saved overwrite preference")
            assertTrue(restored.deleteStaleFiles, "A newly created local user must restore the saved deletion preference")
        }
    }
}
