package io.github.fun7772ei.onecompose.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Refined, thin-stroke One UI 9 style vector icons (pure Jetpack Compose [ImageVector],
 * zero proprietary assets).
 */
object OneIcons {

    /** Crisp thin-stroke chevron back icon matching One UI 9 top bar navigation. */
    val Back: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15.2f, 4.6f)
                lineTo(7.8f, 12f)
                lineTo(15.2f, 19.4f)
            }
        }.build()
    }

    /** Thin-stroke forward chevron (`>`) used in section headers and navigation cards. */
    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneChevronRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9.2f, 5.2f)
                lineTo(16.0f, 12f)
                lineTo(9.2f, 18.8f)
            }
        }.build()
    }

    /** Thin-stroke downward chevron (`∨`) used in collapsible drawer / list sections. */
    val ChevronDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneChevronDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5.6f, 9.2f)
                lineTo(12f, 15.6f)
                lineTo(18.4f, 9.2f)
            }
        }.build()
    }

    /** Thin-stroke hamburger menu (`≡`) used in Calendar, Notes, Voice Recorder, and Interpreter. */
    val Menu: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneMenu",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(4.2f, 6.5f)
                lineTo(19.8f, 6.5f)
                moveTo(4.2f, 12f)
                lineTo(19.8f, 12f)
                moveTo(4.2f, 17.5f)
                lineTo(19.8f, 17.5f)
            }
        }.build()
    }

    /** Thin-stroke magnifying glass matching One UI 9 top bars & bottom search pills. */
    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneSearch",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(10.8f, 3.8f)
                arcToRelative(7.0f, 7.0f, 0f, true, true, 0f, 14.0f)
                arcToRelative(7.0f, 7.0f, 0f, true, true, 0f, -14.0f)
                close()
                moveTo(15.9f, 15.9f)
                lineTo(20.2f, 20.2f)
            }
        }.build()
    }

    /** Thin-stroke close (`×`) used in banners, input chips, and search bars. */
    val Close: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneClose",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(6.2f, 6.2f)
                lineTo(17.8f, 17.8f)
                moveTo(17.8f, 6.2f)
                lineTo(6.2f, 17.8f)
            }
        }.build()
    }

    /** Crisp thin-stroke plus icon matching One UI 9 Clock / Notes top actions. */
    val Add: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneAdd",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(12f, 4.5f)
                lineTo(12f, 19.5f)
                moveTo(4.5f, 12f)
                lineTo(19.5f, 12f)
            }
        }.build()
    }

    /** Refined 3-dot vertical overflow icon with One UI 9 proportions. */
    val MoreVert: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneMoreVert",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            fun addDot(cy: Float) {
                path(fill = SolidColor(Color.Black)) {
                    val r = 1.45f
                    moveTo(12f - r, cy)
                    arcToRelative(r, r, 0f, true, true, 2 * r, 0f)
                    arcToRelative(r, r, 0f, true, true, -2 * r, 0f)
                    close()
                }
            }
            addDot(5.8f)
            addDot(12f)
            addDot(18.2f)
        }.build()
    }

    /** Refined thin-stroke circular info `(i)` icon matching One UI 9 About screens. */
    val Info: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneInfo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
            ) {
                moveTo(12f, 3.2f)
                arcToRelative(8.8f, 8.8f, 0f, true, true, 0f, 17.6f)
                arcToRelative(8.8f, 8.8f, 0f, true, true, 0f, -17.6f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                val r = 1.05f
                moveTo(12f - r, 8.1f)
                arcToRelative(r, r, 0f, true, true, 2 * r, 0f)
                arcToRelative(r, r, 0f, true, true, -2 * r, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(12f, 11.2f)
                lineTo(12f, 16.4f)
            }
        }.build()
    }

    /** Thin-stroke checkmark used inside OnePopupMenu selected items and filter chips. */
    val Check: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneCheck",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.8f, 12.2f)
                lineTo(9.6f, 17.0f)
                lineTo(19.2f, 7.2f)
            }
        }.build()
    }

    /**
     * Thin-stroke Go-To-Top icon (horizontal top bar + upward chevron `^`) measured directly
     * from One UI 9 Gallery's floating scroll-to-top button.
     */
    val GoToTop: ImageVector by lazy {
        ImageVector.Builder(
            name = "OneGoToTop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Top horizontal bar
                moveTo(6.0f, 7.2f)
                lineTo(18.0f, 7.2f)
                // Upward chevron
                moveTo(5.6f, 16.6f)
                lineTo(12.0f, 10.2f)
                lineTo(18.4f, 16.6f)
            }
        }.build()
    }
}
