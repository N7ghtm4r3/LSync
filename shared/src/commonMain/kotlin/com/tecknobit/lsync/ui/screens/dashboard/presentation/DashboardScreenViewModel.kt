package com.tecknobit.lsync.ui.screens.dashboard.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.viewModelScope
import com.tecknobit.equinoxcompose.session.viewmodels.EquinoxViewModel
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.equinoxcore.time.TimeFormatter
import com.tecknobit.lsync.helpers.SyncManager
import com.tecknobit.lsync.localUser
import com.tecknobit.lsync.models.CurrentDeviceInfo
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.enums.DeviceType
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.models.enums.SyncType.INTERNAL
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import com.tecknobit.lsync.repositories.LSyncRepository
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingState
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.FAILED
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.PENDING
import com.tecknobit.lsync.ui.screens.dashboard.states.SyncingStatus.SUCCESS
import com.tecknobit.lsync.utils.canBeOpen
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.path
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
            handleSyncLifecycle(
                usage = {
                    val totalFiles = startLoadSyncingContent(
                        sourceTarget = sourceTarget
                    )

                    val sizeAmount = resolveSizeAmount(
                        sourceTarget = sourceTarget
                    )

                    _syncingState.update {
                        it.copy(
                            totalFilesCount = totalFiles.size.toLong(),
                            sizeAmount = sizeAmount,
                            isLoadingSyncingContent = false
                        )
                    }
                }
            )
        }
    }

    private suspend fun startLoadSyncingContent(
        sourceTarget: PlatformFile,
    ): List<PlatformFile> {
        // TODO: TO REPLACE WITH runBackground
        return withContext(Dispatchers.Default) {
            _syncingState.update {
                it.copy(
                    isLoadingSyncingContent = true
                )
            }

            SyncManager.resolveFolderFiles(
                folder = sourceTarget,
                countDirectories = false
            )
        }
    }

    private suspend fun resolveSizeAmount(
        sourceTarget: PlatformFile,
    ): Long {
        // TODO: TO REPLACE WITH runBackground
        return withContext(Dispatchers.Default) {
            SyncManager.resolveFolderTotalSize(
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

            val status = execSync(
                sourceTarget = sourceTarget,
                destinationTarget = destinationTarget
            )
            if (status != SUCCESS)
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
    ): SyncingStatus {
        handleSyncLifecycle(
            usage = {
                resolveEstimatedTime()

                SyncManager.execSync(
                    source = sourceTarget,
                    destination = destinationTarget,
                    overwrite = localUser.overwriteFiles,
                    removeStale = localUser.deleteStaleFiles,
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
            },
            onSuccess = {
                _syncingState.update {
                    it.copy(
                        isSyncing = false,
                        status = SUCCESS,
                        endTimestamp = TimeFormatter.currentTimestamp()
                    )
                }
            }
        )

        return _syncingState.value.status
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
                overwrittenFiles = 0,
                ignoredFiles = 0,
                estimatedTime = -1,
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
        handleSyncLifecycle(
            usage = {
                val syncDetails = _syncingState.value
                val syncType = resolveSyncType(
                    sourceTarget = sourceTarget,
                    destinationTarget = destinationTarget
                )

                val sync = LSync(
                    destinationDevice = resolveDestinationSyncDevice(
                        syncType = syncType,
                        sourceTarget = sourceTarget,
                        destinationTarget = destinationTarget
                    ),
                    sourceDevice = resolveSourceSyncDevice(
                        syncType = syncType,
                        sourceTarget = sourceTarget,
                        destinationTarget = destinationTarget
                    ),
                    type = syncType,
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
        )
    }

    @Returner
    private fun resolveSyncType(
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile
    ): SyncType {
        val sourceTargetCanBeOpened = sourceTarget.canBeOpen()
        val destinationTargetCanBeOpened = destinationTarget.canBeOpen()

        return when {
            sourceTargetCanBeOpened && destinationTargetCanBeOpened -> INTERNAL

            sourceTargetCanBeOpened -> SOURCE

            destinationTargetCanBeOpened -> DESTINATION

            else -> throw IllegalStateException("Invalid scenario")
        }
    }

    @Returner
    private fun resolveDestinationSyncDevice(
        syncType: SyncType,
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile
    ): LSync.SyncDevice {
        return when (syncType) {
            // TODO: TO RETRIEVE REAL VALUE
            SOURCE -> LSync.SyncDevice(
                deviceId = Random.nextLong().toHexString(),
                deviceName = "DeviceName ${Random.nextLong(1000)}",
                folder = sourceTarget.path,
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
            )

            else -> resolveLocalDevice(
                folder = destinationTarget
            )
        }
    }

    @Returner
    private fun resolveSourceSyncDevice(
        syncType: SyncType,
        sourceTarget: PlatformFile,
        destinationTarget: PlatformFile
    ): LSync.SyncDevice {
        return when (syncType) {
            // TODO: TO RETRIEVE REAL VALUE
            DESTINATION -> LSync.SyncDevice(
                deviceId = Random.nextLong().toHexString(),
                deviceName = "DeviceName ${Random.nextLong(1000)}",
                folder = destinationTarget.path,
                type = DeviceType.entries[Random.nextInt(DeviceType.entries.size)]
            )

            else -> resolveLocalDevice(
                folder = sourceTarget
            )
        }
    }

    @Returner
    private fun resolveLocalDevice(
        folder: PlatformFile
    ): LSync.SyncDevice {
        return LSync.SyncDevice(
            deviceId = CurrentDeviceInfo.deviceId,
            deviceName = CurrentDeviceInfo.name,
            folder = folder.path,
            type = CurrentDeviceInfo.deviceType
        )
    }

    private inline fun <T> handleSyncLifecycle(
        usage: () -> T,
        noinline onSuccess: ((T) -> T)? = null,
        noinline onFail: ((Exception) -> T)? = null,
    ): T? {
        return try {
            val result = usage()

            if (onSuccess != null)
                onSuccess(result)
            else
                result
        } catch (e: Exception) {
            _syncingState.update {
                it.copy(
                    status = FAILED,
                    isSyncing = false,
                    isLoadingSyncingContent = false
                )
            }

            onFail?.invoke(e)
        }
    }

}