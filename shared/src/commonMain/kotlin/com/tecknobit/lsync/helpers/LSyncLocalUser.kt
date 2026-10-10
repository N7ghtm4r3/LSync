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
 */
class LSyncLocalUser : EquinoxLocalUser(
    localStoragePath = LSyncConfig.LOCAL_STORAGE_PATH,
    observableKeys = setOf(THEME_KEY, LANGUAGE_KEY)
) {

    var overwriteFiles: Boolean = false
        private set

    var deleteStaleFiles: Boolean = false
        private set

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

    fun initOverwriteFiles(
        overwriteFiles: Boolean
    ) {
        this.overwriteFiles = overwriteFiles

        savePreference(
            key = OVERWRITE_FILES_KEY,
            value = overwriteFiles
        )
    }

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