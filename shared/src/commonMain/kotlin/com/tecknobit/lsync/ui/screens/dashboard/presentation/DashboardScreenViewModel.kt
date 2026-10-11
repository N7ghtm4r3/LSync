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

/**
 * The **DashboardScreenViewModel** class is the support class used to manage folder selection,
 * synchronization progress, and history persistence
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @see EquinoxViewModel
 *
 * @since 1.0.0
 */
class DashboardScreenViewModel : EquinoxViewModel(
    snackbarHostState = SnackbarHostState()
) {

    /**
     * `_syncingState` the mutable state used to track synchronization progress and outcome
     */
    private val _syncingState = MutableStateFlow(
        value = SyncingState()
    )
    /**
     * `syncingState` the read-only flow exposing synchronization progress and outcome
     */
    val syncingState = _syncingState.asStateFlow()

    /**
     * `sourceTarget` the selected source folder, or `null` before selection
     */
    var sourceTarget: PlatformFile? = null

    /**
     * `destinationTarget` the selected destination folder, or `null` before selection
     */
    var destinationTarget: PlatformFile? = null

    /**
     * Method used to select a source folder and asynchronously load its file count and total size
     *
     * @param sourceTarget The source folder selected for synchronization
     */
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

    /**
     * Method used to mark source loading as active and retrieve the source files
     *
     * @param sourceTarget The source folder to traverse recursively
     *
     * @return the source files as [List] of [PlatformFile]
     */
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

    /**
     * Method used to calculate the source folder size on the default dispatcher
     *
     * @param sourceTarget The source folder to inspect
     *
     * @return the total source file size in bytes as [Long]
     */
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

    /**
     * Method used to store the selected destination folder
     *
     * @param destinationTarget The destination folder selected for synchronization
     */
    fun destinationTargetSelected(
        destinationTarget: PlatformFile,
    ) {
        this.destinationTarget = destinationTarget
    }

    /**
     * Method used to start synchronization asynchronously and save its details after successful file
     * processing
     *
     * @param sourceTarget The source folder providing the files
     * @param destinationTarget The destination folder receiving the files
     */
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

    /**
     * Method used to execute synchronization using the local overwrite and stale-file removal preferences
     *
     * File callbacks update the progress counters. Successful completion records the end timestamp; caught
     * exceptions mark the state as failed
     *
     * @param sourceTarget The source folder providing the files
     * @param destinationTarget The destination folder receiving the files
     *
     * @return the resulting synchronization status as [SyncingStatus]
     */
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

    /**
     * Method used to start a remaining-time estimate based on the processed file count and elapsed time
     *
     * The estimate is expressed in seconds and sampled at 100-millisecond intervals while synchronization is
     * active. Sampling ends when no processed files are available
     */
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

    /**
     * Method used to reset synchronization progress, outcome, and timing for another attempt
     *
     * The selected folders and loaded source details are retained
     */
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

    /**
     * Method used to persist the resolved synchronization role, device details, statistics, and file changes
     *
     * Device details use the current device information for local entries and generated placeholder metadata
     * for external entries
     *
     * @param sourceTarget The source folder providing the files
     * @param destinationTarget The destination folder receiving the files
     */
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

    /**
     * Method used to classify synchronization from the platform open checks for the selected folders
     *
     * Both checks passing produces [INTERNAL]. Only the source check passing produces [SOURCE]; only the
     * destination check passing produces [DESTINATION]. These checks do not establish device identity
     *
     * @param sourceTarget The source folder whose path is checked
     * @param destinationTarget The destination folder whose path is checked
     *
     * @return the synchronization classification as [SyncType]
     * @throws IllegalStateException when neither folder passes the platform open check
     */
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

    /**
     * Method used to create the destination device details stored in synchronization history
     *
     * For [SOURCE], generated placeholder metadata is associated with the source folder path. Other roles
     * use the current device information and destination folder path
     *
     * @param syncType The classification determining whether placeholder or local details are used
     * @param sourceTarget The folder path associated with placeholder details for [SOURCE]
     * @param destinationTarget The folder associated with local destination details
     *
     * @return the resolved destination device details as [LSync.SyncDevice]
     */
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

    /**
     * Method used to create the source device details stored in synchronization history
     *
     * For [DESTINATION], generated placeholder metadata is associated with the destination folder path.
     * Other roles use the current device information and source folder path
     *
     * @param syncType The classification determining whether placeholder or local details are used
     * @param sourceTarget The folder associated with local source details
     * @param destinationTarget The folder path associated with placeholder details for [DESTINATION]
     *
     * @return the resolved source device details as [LSync.SyncDevice]
     */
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

    /**
     * Method used to associate the current device information with a synchronization folder
     *
     * @param folder The folder whose path is stored in the device details
     *
     * @return the current device identifier, name, platform, and supplied folder path as [LSync.SyncDevice]
     */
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

    /**
     * Method used to execute an operation and update synchronization failure state when an exception is
     * caught
     *
     * @param T The result type of the operation and callbacks
     * @param usage The operation to execute
     * @param onSuccess The optional callback transforming the successful operation result
     * @param onFail The optional callback producing a result from a caught exception
     *
     * @return the operation or callback result, or `null` after a failure without a callback, as [T]
     */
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