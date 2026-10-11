package com.tecknobit.lsync.helpers

import com.tecknobit.equinoxcompose.session.EquinoxLocalUser
import com.tecknobit.equinoxcore.annotations.RequiresSuperCall
import com.tecknobit.equinoxcore.helpers.LANGUAGE_KEY
import com.tecknobit.equinoxcore.helpers.THEME_KEY
import com.tecknobit.lsycn.LSyncConfig
import com.tecknobit.lsync.constants.DELETE_STALE_FILES_KEY
import com.tecknobit.lsync.constants.OVERWRITE_FILES_KEY

/**
 * The `LSyncLocalUser` class is useful to manage local application preferences and observe theme changes
 *
 * @author N7ghtm4r3 - Tecknobit
 *
 * @see EquinoxLocalUser
 *
 * @since 1.0.0
 */
class LSyncLocalUser : EquinoxLocalUser(
    localStoragePath = LSyncConfig.LOCAL_STORAGE_PATH,
    observableKeys = setOf(THEME_KEY, LANGUAGE_KEY)
) {

    /**
     * `overwriteFiles` whether existing destination files may be replaced during synchronization
     */
    var overwriteFiles: Boolean = false
        private set

    /**
     * `deleteStaleFiles` whether destination files outside the synchronized paths may be removed
     */
    var deleteStaleFiles: Boolean = false
        private set

    /**
     * Method used to initialize the inherited local user and load synchronization preferences
     *
     * Missing overwrite and stale-file removal preferences default to `false`
     */
    @RequiresSuperCall
    override fun initLocalUser() {
        super.initLocalUser()
        setNullSafePreference<Boolean>(
            key = OVERWRITE_FILES_KEY,
            defPrefValue = false,
            prefInit = { overwriteFiles ->
                this.overwriteFiles = overwriteFiles
            }
        )

        setNullSafePreference<Boolean>(
            key = DELETE_STALE_FILES_KEY,
            defPrefValue = false,
            prefInit = { deleteStaleFiles ->
                this.deleteStaleFiles = deleteStaleFiles
            }
        )
    }

    /**
     * Method used to update and persist the destination file overwrite preference
     *
     * @param overwriteFiles Whether existing destination files may be replaced
     */
    fun initOverwriteFiles(
        overwriteFiles: Boolean
    ) {
        this.overwriteFiles = overwriteFiles

        savePreference(
            key = OVERWRITE_FILES_KEY,
            value = overwriteFiles
        )
    }

    /**
     * Method used to update and persist the stale destination file removal preference
     *
     * @param deleteStaleFiles Whether destination files outside the synchronized paths may be removed
     */
    fun initDeleteStaleFiles(
        deleteStaleFiles: Boolean
    ) {
        this.deleteStaleFiles = deleteStaleFiles

        savePreference(
            key = DELETE_STALE_FILES_KEY,
            value = deleteStaleFiles
        )
    }

}