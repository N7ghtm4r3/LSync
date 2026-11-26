package com.tecknobit.lsync.e2e

import io.github.aryapreetam.parikshan.e2eTest
import io.github.aryapreetam.parikshan.protocol.Selector
import io.github.aryapreetam.parikshan.protocol.first
import kotlin.test.Test

class FolderSelectionE2ETest {
    @Test
    fun userCanReplaceSourceFolderAndKeepTheSelectedDestination() = e2eTest(config = lSyncE2EConfig) {
        openNewSynchronization()
        try {
            withFilePicker("folders/source-initial") {
                click(Selector.Auto("From").first())
            }
            assertVisible(Selector.Text("source-initial"))
            assertFailure("disabled") {
                click(Selector.Auto("Select sync targets"))
            }
            withFilePicker("folders/destination-initial") {
                click(Selector.Auto("To").first())
            }
            assertVisible(Selector.Text("destination-initial"))

            withFilePicker("folders/source-reselected") {
                click(Selector.Text("source-initial").first())
            }

            assertVisible(Selector.Text("source-reselected"))
            assertNotVisible(Selector.Text("source-initial"))
            assertVisible(Selector.Text("destination-initial"))
            assertNotVisible(Selector.Text("Sync completed"))
        } finally {
            click(Selector.Auto("Back"))
        }
        expectHistoryScreen()
    }

    @Test
    fun userCanReplaceDestinationFolderAndKeepTheSelectedSource() = e2eTest(config = lSyncE2EConfig) {
        openNewSynchronization()
        try {
            withFilePicker("folders/source-initial") {
                click(Selector.Auto("From").first())
            }
            assertVisible(Selector.Text("source-initial"))
            withFilePicker("folders/destination-initial") {
                click(Selector.Auto("To").first())
            }
            assertVisible(Selector.Text("destination-initial"))

            withFilePicker("folders/destination-reselected") {
                click(Selector.Text("destination-initial").first())
            }

            assertVisible(Selector.Text("destination-reselected"))
            assertNotVisible(Selector.Text("destination-initial"))
            assertVisible(Selector.Text("source-initial"))
            assertNotVisible(Selector.Text("Sync completed"))
        } finally {
            click(Selector.Auto("Back"))
        }
        expectHistoryScreen()
    }

    @Test
    fun cancellingReselectionKeepsBothSelectedFolders() = e2eTest(config = lSyncE2EConfig) {
        openNewSynchronization()
        try {
            withFilePicker("folders/source-initial") {
                click(Selector.Auto("From").first())
            }
            assertVisible(Selector.Text("source-initial"))
            withFilePicker("folders/destination-initial") {
                click(Selector.Auto("To").first())
            }
            assertVisible(Selector.Text("destination-initial"))

            for (selected in listOf("source-initial", "destination-initial")) {
                withFilePickerCancel {
                    click(Selector.Text(selected).first())
                }
                assertVisible(Selector.Text("source-initial"))
                assertVisible(Selector.Text("destination-initial"))
                assertNotVisible(Selector.Text("Sync completed"))
            }
        } finally {
            click(Selector.Auto("Back"))
        }
        expectHistoryScreen()
    }

    @Test
    fun cancellingSourcePickerKeepsTargetsUnselectedAndSyncDisabled() = e2eTest(config = lSyncE2EConfig) {
        openNewSynchronization()
        try {
            withFilePickerCancel {
                click(Selector.Auto("From").first())
            }

            assertVisible(Selector.Auto("From"))
            assertVisible(Selector.Auto("To"))
            assertFailure("disabled") {
                click(Selector.Auto("Select sync targets"))
            }
            assertVisible(Selector.Text("New sync"))
        } finally {
            click(Selector.Auto("Back"))
        }
        expectHistoryScreen()
    }
}
