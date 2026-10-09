package com.tecknobit.lsync.helpers

import com.tecknobit.equinoxcompose.session.EquinoxLocalUser
import com.tecknobit.equinoxcore.helpers.THEME_KEY

class LSyncLocalUser : EquinoxLocalUser(
    localStoragePath = "resolve_from_settings", // TODO: TO INSERT
    observableKeys = setOf(THEME_KEY)
)