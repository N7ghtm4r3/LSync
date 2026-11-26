package com.tecknobit.lsync.ui.theme.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * `IconRotateClockwise2` the lazily cached vector icon representing processed files
 */
val IconRotateClockwise2: ImageVector
    get() {
        if (_IconRotateClockwise2 != null) {
            return _IconRotateClockwise2!!
        }
        _IconRotateClockwise2 = ImageVector.Builder(
            name = "IconRotateClockwise2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 4.55f)
                arcToRelative(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 6f, 14.9f)
                moveToRelative(0f, -4.45f)
                verticalLineToRelative(5f)
                horizontalLineToRelative(5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.63f, 7.16f)
                lineToRelative(0f, 0.01f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.06f, 11f)
                lineToRelative(0f, 0.01f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.63f, 15.1f)
                lineToRelative(0f, 0.01f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.16f, 18.37f)
                lineToRelative(0f, 0.01f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 19.94f)
                lineToRelative(0f, 0.01f)
            }
        }.build()

        return _IconRotateClockwise2!!
    }

/**
 * `_IconRotateClockwise2` the cached [IconRotateClockwise2] vector initialized on first access
 */
@Suppress("ObjectPropertyName")
private var _IconRotateClockwise2: ImageVector? = null
