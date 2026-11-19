package com.tecknobit.lsync.integration

import kotlin.test.Test

class SyncPreferencesIntegrationTest : SyncPreferencesIntegrationScenarios() {
    @Test
    fun syncPreferencesFixtureRestoresPreviousValuesAfterFailure() =
        restorePreferencesAfterFailedVerification()

    @Test
    fun missingSyncPreferencesDefaultToDisabled() =
        useDisabledDefaultsWhenNoSyncPreferencesAreStored()

    @Test
    fun reinitializationRestoresEnabledSyncPreferences() =
        restoreEnabledSyncPreferencesWhenReinitialized()

    @Test
    fun overwritePreferencePersistsIndependentlyOfDeletion() =
        persistOverwriteWithoutChangingDeletionPreference()

    @Test
    fun deletionPreferencePersistsIndependentlyOfOverwrite() =
        persistDeletionWithoutChangingOverwritePreference()

    @Test
    fun newLocalUserRestoresEnabledSyncPreferences() =
        restoreEnabledSyncPreferencesInANewLocalUser()
}
