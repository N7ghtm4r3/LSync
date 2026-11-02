package com.tecknobit.lsync.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tecknobit.equinoxcore.utilities.AppContext
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SyncPreferencesIntegrationTest : SyncPreferencesIntegrationScenarios() {
    @Test
    fun darkThemeUpdatesTheCurrentLocalUser() {
        applyDarkThemeToTheCurrentLocalUser()
    }

    @Test
    fun lightThemeUpdatesTheCurrentLocalUser() {
        applyLightThemeToTheCurrentLocalUser()
    }

    @Test
    fun newLocalUserRestoresTheSavedTheme() {
        restoreSavedThemeInANewLocalUser()
    }

    @Before
    fun initializeApplicationContext() {
        AppContext.setUp(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext)
    }

    @Test
    fun syncPreferencesFixtureRestoresPreviousValuesAfterFailure() {
        restorePreferencesAfterFailedVerification()
    }

    @Test
    fun missingSyncPreferencesDefaultToDisabled() {
        useDisabledDefaultsWhenNoSyncPreferencesAreStored()
    }

    @Test
    fun reinitializationRestoresEnabledSyncPreferences() {
        restoreEnabledSyncPreferencesWhenReinitialized()
    }

    @Test
    fun overwritePreferencePersistsIndependentlyOfDeletion() {
        persistOverwriteWithoutChangingDeletionPreference()
    }

    @Test
    fun deletionPreferencePersistsIndependentlyOfOverwrite() {
        persistDeletionWithoutChangingOverwritePreference()
    }

    @Test
    fun newLocalUserRestoresEnabledSyncPreferences() {
        restoreEnabledSyncPreferencesInANewLocalUser()
    }
}
