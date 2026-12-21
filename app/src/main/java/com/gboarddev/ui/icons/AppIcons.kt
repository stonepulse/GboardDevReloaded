package com.gboarddev.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom rounded-stroke vector icon set tailored for GboardDev,
 * matching the clean geometric feel of LiveMedia & Stepping Stones.
 */
object AppIcons {

    val Trackpad: ImageVector by lazy {
        vectorIcon("Trackpad") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Rounded trackpad surface
                moveTo(5f, 4f)
                lineTo(19f, 4f)
                quadTo(21f, 4f, 21f, 6f)
                lineTo(21f, 18f)
                quadTo(21f, 20f, 19f, 20f)
                lineTo(5f, 20f)
                quadTo(3f, 20f, 3f, 18f)
                lineTo(3f, 6f)
                quadTo(3f, 4f, 5f, 4f)
                close()
                // Bottom divider
                moveTo(3f, 15.5f)
                lineTo(21f, 15.5f)
                moveTo(12f, 15.5f)
                lineTo(12f, 20f)
                // Cursor arrow
                moveTo(10f, 8f)
                lineTo(15f, 10.5f)
                lineTo(12.3f, 11.4f)
                lineTo(11.3f, 14f)
                close()
            }
        }
    }

    val WritingTools: ImageVector by lazy {
        vectorIcon("WritingTools") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Sparkle
                moveTo(18f, 3f)
                lineTo(18.8f, 5.2f)
                lineTo(21f, 6f)
                lineTo(18.8f, 6.8f)
                lineTo(18f, 9f)
                lineTo(17.2f, 6.8f)
                lineTo(15f, 6f)
                lineTo(17.2f, 5.2f)
                close()
                // Pen body
                moveTo(4f, 20f)
                lineTo(8.5f, 19f)
                lineTo(16.5f, 11f)
                lineTo(13f, 7.5f)
                lineTo(5f, 15.5f)
                close()
            }
        }
    }

    val Rambler: ImageVector by lazy {
        vectorIcon("Rambler") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Mic capsule
                moveTo(12f, 3f)
                arcTo(3f, 3f, 0f, false, true, 15f, 6f)
                lineTo(15f, 11f)
                arcTo(3f, 3f, 0f, false, true, 9f, 11f)
                lineTo(9f, 6f)
                arcTo(3f, 3f, 0f, false, true, 12f, 3f)
                close()
                // Arc
                moveTo(6f, 11f)
                arcTo(6f, 6f, 0f, false, false, 18f, 11f)
                moveTo(12f, 17f)
                lineTo(12f, 21f)
                moveTo(9f, 21f)
                lineTo(15f, 21f)
            }
        }
    }

    val VisualTweaks: ImageVector by lazy {
        vectorIcon("VisualTweaks") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                lineTo(20f, 7f)
                moveTo(4f, 12f)
                lineTo(20f, 12f)
                moveTo(4f, 17f)
                lineTo(20f, 17f)
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(9f, 7f)
                arcTo(2f, 2f, 0f, true, true, 8.99f, 6.99f)
                moveTo(15f, 12f)
                arcTo(2f, 2f, 0f, true, true, 14.99f, 11.99f)
                moveTo(10f, 17f)
                arcTo(2f, 2f, 0f, true, true, 9.99f, 16.99f)
            }
        }
    }

    val Popular: ImageVector by lazy {
        vectorIcon("Popular") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(14.5f, 8.5f)
                lineTo(20.5f, 9.2f)
                lineTo(16f, 13.3f)
                lineTo(17.2f, 19.3f)
                lineTo(12f, 16.3f)
                lineTo(6.8f, 19.3f)
                lineTo(8f, 13.3f)
                lineTo(3.5f, 9.2f)
                lineTo(9.5f, 8.5f)
                close()
            }
        }
    }

    val Diff: ImageVector by lazy {
        vectorIcon("Diff") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                lineTo(12f, 12f)
                moveTo(8f, 8f)
                lineTo(16f, 8f)
                moveTo(8f, 17f)
                lineTo(16f, 17f)
            }
        }
    }

    val Backup: ImageVector by lazy {
        vectorIcon("Backup") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 12f)
                arcTo(8f, 8f, 0f, true, true, 6.3f, 17.6f)
                moveTo(4f, 7f)
                lineTo(4f, 12f)
                lineTo(9f, 12f)
                moveTo(12f, 8f)
                lineTo(12f, 12.5f)
                lineTo(15f, 14f)
            }
        }
    }

    val Link: ImageVector by lazy {
        vectorIcon("Link") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10f, 14f)
                lineTo(14f, 10f)
                moveTo(15f, 13f)
                lineTo(17f, 11f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 6f)
                lineTo(10f, 8f)
                moveTo(9f, 11f)
                lineTo(7f, 13f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 18f)
                lineTo(14f, 16f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        vectorIcon("Copy") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f)
                lineTo(19f, 9f)
                lineTo(19f, 20f)
                lineTo(9f, 20f)
                close()
                moveTo(5f, 15f)
                lineTo(5f, 4f)
                lineTo(15f, 4f)
            }
        }
    }

    val OpenExternal: ImageVector by lazy {
        vectorIcon("OpenExternal") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 5f)
                lineTo(19f, 5f)
                lineTo(19f, 10f)
                moveTo(19f, 5f)
                lineTo(11f, 13f)
                moveTo(10f, 7f)
                lineTo(5f, 7f)
                lineTo(5f, 19f)
                lineTo(17f, 19f)
                lineTo(17f, 14f)
            }
        }
    }

    val Search: ImageVector by lazy {
        vectorIcon("Search") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 4f)
                arcTo(7f, 7f, 0f, true, true, 10.99f, 4f)
                close()
                moveTo(16.2f, 16.2f)
                lineTo(20f, 20f)
            }
        }
    }

    val Keyboard: ImageVector by lazy {
        vectorIcon("Keyboard") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 7f)
                quadTo(3f, 5f, 5f, 5f)
                lineTo(19f, 5f)
                quadTo(21f, 5f, 21f, 7f)
                lineTo(21f, 17f)
                quadTo(21f, 19f, 19f, 19f)
                lineTo(5f, 19f)
                quadTo(3f, 19f, 3f, 17f)
                close()
                moveTo(7f, 9.5f)
                lineTo(7.5f, 9.5f)
                moveTo(11.75f, 9.5f)
                lineTo(12.25f, 9.5f)
                moveTo(16.5f, 9.5f)
                lineTo(17f, 9.5f)
                moveTo(8f, 14.5f)
                lineTo(16f, 14.5f)
            }
        }
    }

    val Restart: ImageVector by lazy {
        vectorIcon("Restart") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, true, true, 17.7f, 6.4f)
                moveTo(20f, 4f)
                lineTo(20f, 8.5f)
                lineTo(15.5f, 8.5f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        vectorIcon("Settings") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8.5f)
                arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 8.5f)
                close()
                moveTo(19.4f, 15f)
                lineTo(21f, 13.5f)
                lineTo(21f, 10.5f)
                lineTo(19.4f, 9f)
                lineTo(18f, 6.2f)
                lineTo(15.5f, 5f)
                lineTo(13.5f, 3f)
                lineTo(10.5f, 3f)
                lineTo(8.5f, 5f)
                lineTo(6f, 6.2f)
                lineTo(4.6f, 9f)
                lineTo(3f, 10.5f)
                lineTo(3f, 13.5f)
                lineTo(4.6f, 15f)
                lineTo(6f, 17.8f)
                lineTo(8.5f, 19f)
                lineTo(10.5f, 21f)
                lineTo(13.5f, 21f)
                lineTo(15.5f, 19f)
                lineTo(18f, 17.8f)
                close()
            }
        }
    }

    private inline fun vectorIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
