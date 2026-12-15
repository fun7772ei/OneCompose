package io.github.fun7772ei.onecompose.lockwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

/**
 * Base [AppWidgetProvider] for Samsung One UI lock screen (Complication / Monotone) widgets.
 *
 * Handles both [onUpdate] and [onAppWidgetOptionsChanged] — which One UI invokes when placing
 * or resizing a complication widget — resolves the granted dp bounds via
 * [OneLockWidgetFlags.resolveGrantedDpSize], and delegates pure [RemoteViews] construction
 * to [buildRemoteViews].
 *
 * OneCompose intentionally declares **no** `<receiver>` in its own `AndroidManifest.xml`;
 * host apps subclass this provider and register their `<receiver>` with both
 * `android.appwidget.provider` and `samsung.appwidget.monotone.info` metadata.
 */
abstract class OneLockWidgetProvider : AppWidgetProvider() {

    /** Target lock screen slot size (`Tiny1x1` or `Small2x1`). */
    abstract val widgetSize: OneLockWidgetSize

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            updateSingleWidget(context, appWidgetManager, appWidgetId, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        updateSingleWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    private fun updateSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        options: Bundle?,
    ) {
        val sizeDp = OneLockWidgetFlags.resolveGrantedDpSize(options, widgetSize)
        val views = buildRemoteViews(
            context = context,
            appWidgetId = appWidgetId,
            sizeDp = sizeDp,
        )
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    /**
     * Constructs the [RemoteViews] for [appWidgetId] sized to [sizeDp].
     * Keep layouts transparent-background and monochrome + alpha-layered so One UI's
     * lock screen color filter tints the widget cleanly to match the clock color.
     */
    abstract fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews

    companion object {
        /**
         * Creates an immutable [PendingIntent] suitable for launching an Activity when the
         * user taps a lock screen widget (unlocking if required).
         */
        fun createActivityPendingIntent(
            context: Context,
            requestCode: Int,
            intent: Intent,
        ): PendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/**
 * Stateless utility for triggering updates or querying active IDs of lock screen widget providers.
 */
object OneLockWidgetUpdater {

    /** Returns all currently bound AppWidget IDs for [providerClass]. */
    fun getInstalledWidgetIds(
        context: Context,
        providerClass: Class<out AppWidgetProvider>,
    ): IntArray {
        val manager = AppWidgetManager.getInstance(context)
        return manager.getAppWidgetIds(ComponentName(context, providerClass))
    }

    /**
     * Broadcasts [AppWidgetManager.ACTION_APPWIDGET_UPDATE] for all active instances of
     * [providerClass]. Returns `true` if at least one widget instance was found and signaled.
     */
    fun requestUpdate(
        context: Context,
        providerClass: Class<out AppWidgetProvider>,
    ): Boolean {
        val ids = getInstalledWidgetIds(context, providerClass)
        if (ids.isEmpty()) return false
        val intent = Intent(context, providerClass).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        }
        context.sendBroadcast(intent)
        return true
    }
}
