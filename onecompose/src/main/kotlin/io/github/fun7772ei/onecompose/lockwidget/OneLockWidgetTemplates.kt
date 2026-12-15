package io.github.fun7772ei.onecompose.lockwidget

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import io.github.fun7772ei.onecompose.R
import kotlin.math.roundToInt

/**
 * Ready-to-use transparent, monochrome-safe [RemoteViews] builders for Samsung One UI
 * lock screen (Complication / Monotone) widgets.
 *
 * Every template binds its root container (`R.id.one_lock_widget_root`) for tap actions
 * and accessibility descriptions, uses `fontFamily="sec"` (gracefully falling back on
 * non-Samsung devices), and avoids opaque card backgrounds so One UI's host container
 * blur and monotone clock tint apply seamlessly.
 */
object OneLockWidgetTemplates {

    /**
     * 1x1 square metric widget (`@layout/one_lock_widget_square_metric`).
     *
     * Supports an optional top [label], prominent [value], and an optional live
     * [Chronometer] countdown via [countdownBaseElapsedRealtimeMs] (e.g.
     * `SystemClock.elapsedRealtime() + remainingMs`) that ticks on the lock screen
     * without waking the app process.
     */
    fun squareMetric(
        context: Context,
        value: CharSequence,
        label: CharSequence? = null,
        countdownBaseElapsedRealtimeMs: Long? = null,
        countdownFormat: String? = null,
        contentDescription: CharSequence? = null,
        onClick: PendingIntent? = null,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.one_lock_widget_square_metric)
        views.setTextViewText(R.id.one_lock_widget_value, value)
        bindOptionalText(views, R.id.one_lock_widget_label, label)
        bindOptionalCountdown(
            views = views,
            viewId = R.id.one_lock_widget_countdown,
            baseElapsedRealtimeMs = countdownBaseElapsedRealtimeMs,
            format = countdownFormat,
        )
        bindRootInteraction(views, contentDescription, onClick)
        return views
    }

    /**
     * 1x1 square icon + metric widget (`@layout/one_lock_widget_square_icon_metric`).
     *
     * Provide a single-color (preferably white) vector/PNG drawable in [iconRes] so One UI's
     * monotone color filter tints the icon alongside the text.
     */
    fun squareIconMetric(
        context: Context,
        @DrawableRes iconRes: Int,
        value: CharSequence,
        label: CharSequence? = null,
        contentDescription: CharSequence? = null,
        onClick: PendingIntent? = null,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.one_lock_widget_square_icon_metric)
        views.setImageViewResource(R.id.one_lock_widget_icon, iconRes)
        views.setTextViewText(R.id.one_lock_widget_value, value)
        bindOptionalText(views, R.id.one_lock_widget_label, label)
        bindRootInteraction(views, contentDescription, onClick)
        return views
    }

    /**
     * 2x1 wide text / status widget (`@layout/one_lock_widget_wide_metric`).
     */
    fun wideMetric(
        context: Context,
        title: CharSequence,
        value: CharSequence,
        subtitle: CharSequence? = null,
        countdownBaseElapsedRealtimeMs: Long? = null,
        countdownFormat: String? = null,
        contentDescription: CharSequence? = null,
        onClick: PendingIntent? = null,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.one_lock_widget_wide_metric)
        views.setTextViewText(R.id.one_lock_widget_title, title)
        views.setTextViewText(R.id.one_lock_widget_value, value)
        bindOptionalText(views, R.id.one_lock_widget_subtitle, subtitle)
        bindOptionalCountdown(
            views = views,
            viewId = R.id.one_lock_widget_countdown,
            baseElapsedRealtimeMs = countdownBaseElapsedRealtimeMs,
            format = countdownFormat,
        )
        bindRootInteraction(views, contentDescription, onClick)
        return views
    }

    /**
     * 2x1 wide progress bar widget (`@layout/one_lock_widget_wide_progress`).
     *
     * [progress] is clamped to `0f..1f` and rendered using the monotone capsule
     * `@drawable/one_lock_widget_progress_bar` (`#48FFFFFF` track / `#FFFFFFFF` fill).
     */
    fun wideProgress(
        context: Context,
        title: CharSequence,
        valueText: CharSequence,
        progress: Float,
        subtitle: CharSequence? = null,
        contentDescription: CharSequence? = null,
        onClick: PendingIntent? = null,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.one_lock_widget_wide_progress)
        val scaledProgress = (progress.coerceIn(0f, 1f) * 1000f).roundToInt()
        views.setTextViewText(R.id.one_lock_widget_title, title)
        views.setTextViewText(R.id.one_lock_widget_value, valueText)
        views.setProgressBar(R.id.one_lock_widget_progress, 1000, scaledProgress, false)
        bindOptionalText(views, R.id.one_lock_widget_subtitle, subtitle)
        bindRootInteraction(views, contentDescription, onClick)
        return views
    }

    /**
     * 1x1 or 2x1 Canvas-rendered monotone graphic widget (`@layout/one_lock_widget_graphic`).
     *
     * Pair with [OneLockWidgetCanvas] to draw crisp hi-DPI alpha-layered rings, dials,
     * charts, or custom progress bars.
     */
    fun graphic(
        context: Context,
        bitmap: Bitmap,
        contentDescription: CharSequence? = null,
        onClick: PendingIntent? = null,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.one_lock_widget_graphic)
        views.setImageViewBitmap(R.id.one_lock_widget_image, bitmap)
        bindRootInteraction(views, contentDescription, onClick)
        return views
    }

    private fun bindOptionalText(
        views: RemoteViews,
        viewId: Int,
        text: CharSequence?,
    ) {
        if (text.isNullOrEmpty()) {
            views.setViewVisibility(viewId, View.GONE)
        } else {
            views.setTextViewText(viewId, text)
            views.setViewVisibility(viewId, View.VISIBLE)
        }
    }

    private fun bindOptionalCountdown(
        views: RemoteViews,
        viewId: Int,
        baseElapsedRealtimeMs: Long?,
        format: String?,
    ) {
        if (baseElapsedRealtimeMs != null) {
            views.setViewVisibility(viewId, View.VISIBLE)
            views.setChronometerCountDown(viewId, true)
            views.setChronometer(viewId, baseElapsedRealtimeMs, format, true)
        } else {
            views.setChronometer(viewId, 0L, null, false)
            views.setViewVisibility(viewId, View.GONE)
        }
    }

    private fun bindRootInteraction(
        views: RemoteViews,
        contentDescription: CharSequence?,
        onClick: PendingIntent?,
    ) {
        if (contentDescription != null) {
            views.setContentDescription(R.id.one_lock_widget_root, contentDescription)
        }
        if (onClick != null) {
            views.setOnClickPendingIntent(R.id.one_lock_widget_root, onClick)
        }
    }
}
