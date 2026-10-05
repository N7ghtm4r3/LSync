package com.tecknobit.lsync.ui.screens.dashboard.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.helpers.SyncManager
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingState
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.FAILED
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.PENDING
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.SUCCESS
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

class DashboardScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    private val _syncingState = MutableStateFlow(
        value = SyncingState()
    )
    val syncingState = _syncingState.asStateFlow()

    var sourceTarget: PlatformFile? = null

    var destinationTarget: PlatformFile? = null

    fun sourceTargetSelected(
        sourceTarget: PlatformFile,
    ) {
        this.sourceTarget = sourceTarget
        val totalFiles = SyncManager.resolveTotalFiles(
            folder = sourceTarget
        )

        _syncingState.update {
            it.copy(
                totalFiles = totalFiles,
                estimatedTime = Random.nextLong(1000000)
            )
        }
    }

    fun destinationTargetSelected(
        destinationTarget: PlatformFile,
    ) {
        this.destinationTarget = destinationTarget
    }

    fun startSync(
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile,
    ) {
        viewModelScope.launch {
            _syncingState.update {
                it.copy(
                    startTimestamp = TimeFormatter.currentTimestamp(),
                    isSyncing = true
                )
            }

            val syncSuccess = execSync(
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget
            )
            if (!syncSuccess)
                return@launch

            saveSync(
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget
            )
        }
    }

    // TODO: TO REMOVE
    private suspend fun fakeLogic(): Boolean {
        val times = Random.nextInt(10)
        var j = 0

        while (j < times) {
            _syncingState.update {
                it.copy(
                    syncedFiles = it.syncedFiles + Random.nextInt(100),
                    addedFiles = it.addedFiles + Random.nextInt(100),
                    removedFiles = it.removedFiles + Random.nextInt(100),
                )
            }

            j++
            delay(1.seconds)
        }

        _syncingState.update {
            it.copy(
                syncedFiles = it.totalFilesCount,
                isSyncing = false,
                status = if (Random.nextBoolean())
                    SUCCESS
                else
                    FAILED,
                endTimestamp = TimeFormatter.currentTimestamp()
            )
        }

        return _syncingState.value.status == SUCCESS
    }

    private suspend fun execSync(
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile,
    ): Boolean {
        delay(1.seconds)

        val status = try {
            SyncManager.execSync(
                sourceFolder = sourceTarget,
                destinationFolder = destinationTarget,
                overwrite = true, // TODO USE FROM PREFS
                removeStale = false, // TODO USE FROM PREFS
                onFileAdded = {

                },
                onFileOverwritten = {

                },
                onFileRemoved = {

                }
            )

            SUCCESS
        } catch (_: Exception) {
            FAILED
        }

        _syncingState.update {
            it.copy(
                syncedFiles = it.totalFilesCount,
                isSyncing = false,
                status = status,
                endTimestamp = TimeFormatter.currentTimestamp()
            )
        }

        return status == SUCCESS
    }

    fun retry() {
        _syncingState.update {
            it.copy(
                syncedFiles = 0,
                addedFiles = 0,
                removedFiles = 0,
                isSyncing = false,
                status = PENDING,
                startTimestamp = 0,
                endTimestamp = 0
            )
        }
    }

    private suspend fun saveSync(
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile
    ) {
        // TODO: TO RETRIEVE REAL VALUE
        val syncDetails = _syncingState.value
        val sync = LSync(
            destinationDevice = LSync.SyncDevice(
                deviceId = Random.nextLong().toHexString(),
                deviceName = "DeviceName ${Random.nextLong(1000)}",
                folder = destinationTarget.name,
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
            ),
            sourceDevice = LSync.SyncDevice(
                deviceId = Random.nextLong().toHexString(),
                deviceName = "DeviceName ${Random.nextLong(1000)}",
                folder = sourceTarget.name,
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
            ),
            type = SyncType.entries[Random.nextInt(SyncType.entries.size)],
            stats = LSync.SyncStats(
                duration = syncDetails.syncDurationMillis,
                size = syncDetails.sizeAmount,
                overwrittenFile = syncDetails.overwrittenFiles
            ),
            diff = LSync.SyncDiff(
                addedFiles = syncDetails.addedFiles,
                removedFiles = syncDetails.removedFiles
            )
        )

        LSyncRepository.saveSync(
            lSync = sync
        )
    }

}