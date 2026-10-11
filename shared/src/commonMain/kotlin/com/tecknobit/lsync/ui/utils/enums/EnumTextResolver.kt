@file:EnumUtils

package com.tecknobit.lsync.ui.utils

import androidx.compose.runtime.Composable
import com.tecknobit.equinoxcore.annotations.EnumUtils
import com.tecknobit.equinoxcore.annotations.Returner
import com.tecknobit.lsync.models.enums.SyncType
import com.tecknobit.lsync.models.enums.SyncType.DESTINATION
import com.tecknobit.lsync.models.enums.SyncType.SOURCE
import lsync.shared.generated.resources.Res
import lsync.shared.generated.resources.from
import lsync.shared.generated.resources.internal
import lsync.shared.generated.resources.to
import org.jetbrains.compose.resources.stringResource

fun Enum<*>.prettyName(): String {
    return name
        .lowercase()
        .replaceFirstChar { it.uppercase() }
}

@Returner
@Composable
fun SyncType.resolveText(): String {
    val resource = when (this) {
        SOURCE -> Res.string.to

        DESTINATION -> Res.string.from

        else -> Res.string.internal
    }

    return stringResource(resource)
}