package com.tecknobit.lsync.integration

import com.tecknobit.kmprefs.KMPrefs
import com.tecknobit.lsycn.LSyncConfig
import com.tecknobit.lsync.constants.DELETE_STALE_FILES_KEY
import com.tecknobit.lsync.constants.OVERWRITE_FILES_KEY
import com.tecknobit.lsync.localUser
import com.tecknobit.lsync.helpers.LSyncLocalUser
import kotlinx.serialization.json.JsonObject
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds

abstract class SyncPreferencesIntegrationScenarios {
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
