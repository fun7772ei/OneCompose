package io.github.fun7772ei.onecompose.consumer

import android.content.Context
import android.widget.RemoteViews
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetCanvas
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetDpSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetProvider
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetTemplates

class ConsumerLockWidgetProvider : OneLockWidgetProvider() {

    override val widgetSize: OneLockWidgetSize = OneLockWidgetSize.Tiny1x1

    override fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews {
        val bitmap = OneLockWidgetCanvas.renderCircularGaugeBitmap(
            context = context,
            sizeDp = sizeDp,
            progress = 0.72f,
            valueText = "72%",
            label = "OK",
        )
        return OneLockWidgetTemplates.graphic(
            context = context,
            bitmap = bitmap,
            contentDescription = "Consumer widget 72%",
        )
    }
}
