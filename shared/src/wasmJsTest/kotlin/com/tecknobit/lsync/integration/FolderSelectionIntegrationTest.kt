package com.tecknobit.lsync.integration

import kotlin.test.Test

class FolderSelectionIntegrationTest : FolderSelectionIntegrationScenarios() {
    @Test
    fun replacingSourceRecalculatesItsFilesAndSizeWithoutChangingDestination() =
        replaceSelectedSourceAndRecalculateItsContents()

    @Test
    fun replacingDestinationKeepsTheSourceMetadataAndLeavesBothFoldersUnchanged() =
        replaceSelectedDestinationAndKeepTheSourceContents()
}
