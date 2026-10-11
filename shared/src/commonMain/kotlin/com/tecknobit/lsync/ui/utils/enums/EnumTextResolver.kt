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

/**
 * Method used to format an enum name with a capitalized first character and lowercase remaining characters
 *
 * @receiver The enum entry whose name is formatted
 *
 * @return the formatted enum name as [String]
 */
fun Enum<*>.prettyName(): String {
    return name
        .lowercase()
        .replaceFirstChar { it.uppercase() }
}

/**
 * Method used to resolve the localized direction label for a synchronization role
 *
 * @receiver The role represented by the label
 *
 * @return the destination direction label for [SyncType.SOURCE], the source direction label for
 *     [SyncType.DESTINATION], or the internal synchronization label for other roles, as [String]
 */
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