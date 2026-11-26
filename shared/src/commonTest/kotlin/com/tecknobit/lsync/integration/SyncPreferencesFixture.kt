package com.tecknobit.lsync.integration

import com.tecknobit.kmprefs.KMPrefs
import com.tecknobit.lsycn.LSyncConfig
import com.tecknobit.lsync.constants.DELETE_STALE_FILES_KEY
import com.tecknobit.lsync.constants.OVERWRITE_FILES_KEY
import com.tecknobit.lsync.localUser
import kotlinx.serialization.json.JsonObject
import kotlin.test.assertEquals

internal class SyncPreferencesFixture {
    private val previousOverwrite = localUser.overwriteFiles
    private val previousDelete = localUser.deleteStaleFiles
    private val preferences = KMPrefs(LSyncConfig.LOCAL_STORAGE_PATH)
    private val storedOverwrite = preferences.retrieve<Boolean>(OVERWRITE_FILES_KEY)
    private val storedDelete = preferences.retrieve<Boolean>(DELETE_STALE_FILES_KEY)

    fun select(overwrite: Boolean, deleteStale: Boolean) {
        localUser.initOverwriteFiles(overwrite)
        localUser.initDeleteStaleFiles(deleteStale)
        assertEquals(overwrite, localUser.overwriteFiles)
        assertEquals(deleteStale, localUser.deleteStaleFiles)
        assertEquals(overwrite, preferences.retrieve<Boolean>(OVERWRITE_FILES_KEY))
        assertEquals(deleteStale, preferences.retrieve<Boolean>(DELETE_STALE_FILES_KEY))
    }

    fun clearStoredPreferences() {
        preferences.removeValue(OVERWRITE_FILES_KEY)
        preferences.removeValue(DELETE_STALE_FILES_KEY)
        localUser.updateDynamicAccountData(JsonObject(emptyMap()))
    }

    fun close() {
        try {
            localUser.initOverwriteFiles(previousOverwrite)
            localUser.initDeleteStaleFiles(previousDelete)
        } finally {
            preferences.store(OVERWRITE_FILES_KEY, storedOverwrite)
            preferences.store(DELETE_STALE_FILES_KEY, storedDelete)
        }
    }
}

internal suspend fun withSyncPreferences(
    overwrite: Boolean = true,
    deleteStale: Boolean = true,
    verify: suspend () -> Unit,
) {
    val fixture = SyncPreferencesFixture()
    try {
        fixture.select(overwrite, deleteStale)
        verify()
    } finally {
        fixture.close()
    }
}
