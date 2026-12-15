package io.github.fun7772ei.onecompose.lockwidget

import android.appwidget.AppWidgetManager
import android.graphics.Color
import android.os.Bundle
import android.util.SizeF
import androidx.compose.runtime.Immutable
import androidx.core.os.BundleCompat
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Samsung One UI lock screen (Complication / Monotone) widget size slots.
 *
 * One UI's lock screen complication picker accepts `tiny` (1x1) and `small` (2x1).
 * Default dimensions reflect real measurements on Galaxy S25 (One UI 9.0, 420 dpi).
 */
enum class OneLockWidgetSize(
    val defaultWidthDp: Int,
    val defaultHeightDp: Int,
    val sizeFlag: Int,
    val targetCellWidth: Int,
    val targetCellHeight: Int,
) {
    /** 1x1 square complication slot (~61dp x 61dp on Galaxy S25). */
    Tiny1x1(
        defaultWidthDp = 61,
        defaultHeightDp = 61,
        sizeFlag = OneLockWidgetFlags.SIZE_TINY,
        targetCellWidth = 1,
        targetCellHeight = 1,
    ),

    /** 2x1 wide complication slot (~137dp x 61dp on Galaxy S25). */
    Small2x1(
        defaultWidthDp = 137,
        defaultHeightDp = 61,
        sizeFlag = OneLockWidgetFlags.SIZE_SMALL,
        targetCellWidth = 2,
        targetCellHeight = 1,
    ),
}

/**
 * Resolved widget bounds in density-independent pixels (dp).
 */
@Immutable
data class OneLockWidgetDpSize(
    val widthDp: Int,
    val heightDp: Int,
)

/**
 * Bit flags and metadata constants recognized by Samsung One UI's AppWidgetServiceImpl
 * and AOD/LockScreen complication host (`com.samsung.android.app.aodservice`).
 */
object OneLockWidgetFlags {
    /** Metadata key for Samsung monotone lock screen widget XML (`<samsung-appwidget-info>`). */
    const val META_DATA_MONOTONE_INFO: String = "samsung.appwidget.monotone.info"

    /** One UI complication widget category bit (`0x2000` = 8192). */
    const val WIDGET_CATEGORY_COMPLICATION: Int = 0x2000

    // targetHost flags
    const val HOST_HOME: Int = 0x00000001
    const val HOST_LOCK_AND_AOD: Int = 0x00000002
    const val HOST_COVER: Int = 0x00000004
    const val HOST_EDGE: Int = 0x00000008
    const val HOST_DEX_HOME: Int = 0x00000010
    const val HOST_SMART_PAGE: Int = 0x00000020

    /** Combined host flag for lock screen, AOD, and flip cover screen (`0x6`). */
    const val HOST_LOCK_AOD_AND_COVER: Int = HOST_LOCK_AND_AOD or HOST_COVER

    // widgetSize flags
    const val SIZE_TINY: Int = 0x00000001
    const val SIZE_SMALL: Int = 0x00000002
    const val SIZE_WIDE_SMALL: Int = 0x00000004
    const val SIZE_MEDIUM: Int = 0x00000008
    const val SIZE_LARGE: Int = 0x00000010
    const val SIZE_EXTRA_LARGE: Int = 0x00000020
    const val SIZE_EXTRA_LARGE_LONG: Int = 0x00000040

    // widgetStyle flags
    const val STYLE_COLORFUL: Int = 0x00000001
    const val STYLE_MONOTONE: Int = 0x00000002

    /**
     * Resolves the granted dp bounds for a lock screen widget from [AppWidgetManager] options.
     * Prefers [AppWidgetManager.OPTION_APPWIDGET_SIZES] (`ArrayList<SizeF>`) and falls back
     * to `OPTION_APPWIDGET_MIN_WIDTH` / `OPTION_APPWIDGET_MIN_HEIGHT` and [widgetSize] defaults.
     */
    fun resolveGrantedDpSize(
        options: Bundle?,
        widgetSize: OneLockWidgetSize,
    ): OneLockWidgetDpSize {
        if (options == null) {
            return OneLockWidgetDpSize(widgetSize.defaultWidthDp, widgetSize.defaultHeightDp)
        }
        val sizeList = BundleCompat.getParcelableArrayList(
            options,
            AppWidgetManager.OPTION_APPWIDGET_SIZES,
            SizeF::class.java,
        )
        val candidates = sizeList?.map { it.width to it.height }.orEmpty()
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        return selectGrantedDpSize(
            candidates = candidates,
            minWidthDp = minW,
            minHeightDp = minH,
            widgetSize = widgetSize,
        )
    }

    /**
     * Pure selection helper for choosing the best matching `(widthDp, heightDp)` candidate.
     */
    fun selectGrantedDpSize(
        candidates: List<Pair<Float, Float>>,
        minWidthDp: Int,
        minHeightDp: Int,
        widgetSize: OneLockWidgetSize,
    ): OneLockWidgetDpSize {
        val valid = candidates.filter { (w, h) -> w > 0f && h > 0f }
        if (valid.isNotEmpty()) {
            val best = when (widgetSize) {
                OneLockWidgetSize.Tiny1x1 -> valid.minByOrNull { (w, h) ->
                    abs(w - h) + abs(w - widgetSize.defaultWidthDp) * 0.01f
                }

                OneLockWidgetSize.Small2x1 -> valid.maxByOrNull { (w, _) -> w }
            }
            if (best != null) {
                return OneLockWidgetDpSize(
                    widthDp = best.first.roundToInt().coerceAtLeast(1),
                    heightDp = best.second.roundToInt().coerceAtLeast(1),
                )
            }
        }
        return OneLockWidgetDpSize(
            widthDp = if (minWidthDp > 0) minWidthDp else widgetSize.defaultWidthDp,
            heightDp = if (minHeightDp > 0) minHeightDp else widgetSize.defaultHeightDp,
        )
    }
}

/**
 * Alpha-layered monochrome tones calibrated for Samsung One UI's
 * `ComplicationWidgetHostView` monotone color filter (`SRC_IN` tinting).
 */
object OneLockWidgetTone {
    /** 100% alpha — primary values, active arcs, main icons. */
    const val PRIMARY_ALPHA: Int = 255

    /** ~78% alpha — labels, titles, countdown text. */
    const val SECONDARY_ALPHA: Int = 200

    /** ~55% alpha — secondary progress arcs, subtle separators. */
    const val SUBTLE_ALPHA: Int = 140

    /** 20% alpha — gauge / progress bar background tracks. */
    const val TRACK_ALPHA: Int = 51

    /**
     * Produces an ARGB color combining [alpha] (0..255) with the RGB channels of [baseColor].
     * Defaults to [Color.WHITE] so bitmaps look crisp both under One UI's `SRC_IN` monotone
     * color filter and in dark/frosted fallback previews.
     */
    fun monotoneColor(
        alpha: Int,
        baseColor: Int = Color.WHITE,
    ): Int = Color.argb(
        alpha.coerceIn(0, 255),
        Color.red(baseColor),
        Color.green(baseColor),
        Color.blue(baseColor),
    )
}
