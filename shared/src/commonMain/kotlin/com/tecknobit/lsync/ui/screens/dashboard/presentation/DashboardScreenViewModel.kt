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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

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

        viewModelScope.launch {
            val totalFiles = startLoadSyncingContent(
                sourceTarget = sourceTarget
            )

            _syncingState.update {
                it.copy(
                    totalFilesCount = totalFiles.size.toLong(),
                    sizeAmount = SyncManager.resolveFolderTotalSize(
                        folder = sourceTarget
                    ),
                    isLoadingSyncingContent = false
                )
            }
        }
    }

    private suspend fun startLoadSyncingContent(
        sourceTarget: PlatformFile,
    ): List<PlatformFile> {
        _syncingState.update {
            it.copy(
                isLoadingSyncingContent = true
            )
        }

        return withContext(Dispatchers.Default) {
            SyncManager.resolveFolderFiles(
                folder = sourceTarget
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

    private suspend fun execSync(
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile,
    ): Boolean {
        resolveEstimatedTime()

        val status = try {
            SyncManager.execSync(
                sourceFolder = sourceTarget,
                destinationFolder = destinationTarget,
                overwrite = true, // TODO USE FROM PREFS
                removeStale = true, // TODO USE FROM PREFS
                onFileSkipped = {
                    _syncingState.update { current ->
                        current.copy(
                            syncedFiles = current.syncedFiles + 1,
                            ignoredFiles = current.ignoredFiles + 1
                        )
                    }
                },
                onFileAdded = {
                    _syncingState.update { current ->
                        current.copy(
                            syncedFiles = current.syncedFiles + 1,
                            addedFiles = current.addedFiles + 1
                        )
                    }
                },
                onFileOverwritten = {
                    _syncingState.update { current ->
                        current.copy(
                            syncedFiles = current.syncedFiles + 1,
                            overwrittenFiles = current.overwrittenFiles + 1
                        )
                    }
                },
                onFileRemoved = {
                    _syncingState.update { current ->
                        current.copy(
                            removedFiles = current.removedFiles + 1
                        )
                    }
                }
            )

            SUCCESS
        } catch (_: Exception) {
            FAILED
        }

        _syncingState.update {
            it.copy(
                isSyncing = false,
                status = status,
                endTimestamp = TimeFormatter.currentTimestamp()
            )
        }

        return status == SUCCESS
    }

    private fun resolveEstimatedTime() {
        val totalFiles = _syncingState.value.totalFilesCount
        val startTime = _syncingState.value.startTimestamp

        viewModelScope.launch {
            while (_syncingState.value.isSyncing) {
                delay(100.milliseconds)

                val syncedFiles = _syncingState.value.syncedFiles
                val now = TimeFormatter.currentTimestamp()

                if (syncedFiles == 0L || now == 0L)
                    break

                val filesPerSecond = syncedFiles / ((now - startTime) / 1000.0)
                val remainingFiles = totalFiles - syncedFiles

                _syncingState.update { current ->
                    current.copy(
                        estimatedTime = (remainingFiles / filesPerSecond).toLong()
                    )
                }
            }
        }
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
                ignoredFiles = syncDetails.ignoredFiles
            ),
            diff = LSync.SyncDiff(
                addedFiles = syncDetails.addedFiles,
                removedFiles = syncDetails.removedFiles,
                overwrittenFile = syncDetails.overwrittenFiles
            )
        )

        LSyncRepository.saveSync(
            lSync = sync
        )
    }

}