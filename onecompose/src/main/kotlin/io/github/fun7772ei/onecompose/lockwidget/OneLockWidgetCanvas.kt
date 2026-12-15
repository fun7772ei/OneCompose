package io.github.fun7772ei.onecompose.lockwidget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * High-DPI transparent monotone [Bitmap] / [Canvas] rendering helpers calibrated for
 * Samsung One UI lock screen (Complication / Monotone) widgets.
 *
 * Drawing uses single-hue alpha layering ([OneLockWidgetTone]) on a transparent `ARGB_8888`
 * bitmap so One UI's `ComplicationWidgetHostView` monotone color filter preserves visual
 * hierarchy across every wallpaper, lock clock color, and AOD state.
 */
object OneLockWidgetCanvas {

    /**
     * Allocates a density-scaled transparent `ARGB_8888` [Bitmap] matching [sizeDp] and
     * invokes [draw] with the [Canvas] pre-scaled into dp coordinates `(widthDp, heightDp)`.
     */
    fun renderMonotoneBitmap(
        context: Context,
        sizeDp: OneLockWidgetDpSize,
        minDensity: Float = 2f,
        maxDensity: Float = 4f,
        draw: Canvas.(widthDp: Float, heightDp: Float) -> Unit,
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(minDensity, maxDensity)
        val widthDp = sizeDp.widthDp.coerceAtLeast(1).toFloat()
        val heightDp = sizeDp.heightDp.coerceAtLeast(1).toFloat()
        val pxW = max(1, (widthDp * density).roundToInt())
        val pxH = max(1, (heightDp * density).roundToInt())

        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888).apply {
            this.density = (density * 160f).roundToInt()
            eraseColor(Color.TRANSPARENT)
        }
        val canvas = Canvas(bitmap)
        canvas.scale(density, density)
        canvas.draw(widthDp, heightDp)
        return bitmap
    }

    /**
     * Renders a One UI 9 style 1x1 circular ring gauge with optional secondary arc and center label.
     *
     * @param progress Primary arc fraction (`0f..1f`), drawn at [OneLockWidgetTone.PRIMARY_ALPHA].
     * @param secondaryProgress Optional subtle secondary fraction (`0f..1f`), drawn at
     * [OneLockWidgetTone.SUBTLE_ALPHA] behind the primary arc.
     * @param sweepAngle Total arc sweep in degrees (default `270f` for open-bottom One UI dial;
     * use `360f` for a closed ring).
     */
    fun renderCircularGaugeBitmap(
        context: Context,
        sizeDp: OneLockWidgetDpSize = OneLockWidgetDpSize(
            OneLockWidgetSize.Tiny1x1.defaultWidthDp,
            OneLockWidgetSize.Tiny1x1.defaultHeightDp,
        ),
        progress: Float,
        valueText: String,
        label: String? = null,
        secondaryProgress: Float? = null,
        sweepAngle: Float = 270f,
        strokeWidthDp: Float = 5f,
        baseColor: Int = Color.WHITE,
    ): Bitmap = renderMonotoneBitmap(context, sizeDp) { w, h ->
        val minDim = min(w, h)
        val padding = max(6f, strokeWidthDp / 2f + 4f)
        val diameter = max(10f, minDim - padding * 2f)
        val left = (w - diameter) / 2f
        val top = (h - diameter) / 2f
        val oval = RectF(left, top, left + diameter, top + diameter)

        val clampedSweep = sweepAngle.coerceIn(90f, 360f)
        val startAngle = if (clampedSweep >= 359.5f) {
            -90f
        } else {
            90f + (360f - clampedSweep) / 2f
        }

        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = strokeWidthDp
        }

        // Track
        arcPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.TRACK_ALPHA, baseColor)
        drawArc(oval, startAngle, clampedSweep, false, arcPaint)

        // Optional secondary arc
        if (secondaryProgress != null) {
            val sec = secondaryProgress.coerceIn(0f, 1f)
            if (sec > 0.001f) {
                arcPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.SUBTLE_ALPHA, baseColor)
                drawArc(oval, startAngle, clampedSweep * sec, false, arcPaint)
            }
        }

        // Primary arc
        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0.001f) {
            arcPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.PRIMARY_ALPHA, baseColor)
            drawArc(oval, startAngle, clampedSweep * clamped, false, arcPaint)
        }

        val cx = w / 2f
        val cy = h / 2f

        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.PRIMARY_ALPHA, baseColor)
            textAlign = Paint.Align.CENTER
            typeface = createOneWidgetTypeface(bold = true)
            textSize = (diameter * if (valueText.length <= 3) 0.28f else 0.22f).coerceIn(9f, 16f)
        }

        if (label.isNullOrBlank()) {
            drawCenteredText(valueText, cx, cy, valuePaint)
        } else {
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.SECONDARY_ALPHA, baseColor)
                textAlign = Paint.Align.CENTER
                typeface = createOneWidgetTypeface(bold = false)
                textSize = (diameter * 0.165f).coerceIn(7f, 10.5f)
            }
            if (clampedSweep < 330f) {
                drawCenteredText(valueText, cx, cy - 1.5f, valuePaint)
                drawCenteredText(label, cx, top + diameter - 2f, labelPaint)
            } else {
                drawCenteredText(valueText, cx, cy - 3.5f, valuePaint)
                drawCenteredText(label, cx, cy + 7.5f, labelPaint)
            }
        }
    }

    /**
     * Renders a 2x1 wide dual circular dial graphic (two side-by-side monotone gauges).
     */
    fun renderDualDialBitmap(
        context: Context,
        sizeDp: OneLockWidgetDpSize = OneLockWidgetDpSize(
            OneLockWidgetSize.Small2x1.defaultWidthDp,
            OneLockWidgetSize.Small2x1.defaultHeightDp,
        ),
        leftProgress: Float,
        leftValue: String,
        leftLabel: String,
        rightProgress: Float,
        rightValue: String,
        rightLabel: String,
        strokeWidthDp: Float = 4.2f,
        baseColor: Int = Color.WHITE,
    ): Bitmap = renderMonotoneBitmap(context, sizeDp) { w, h ->
        val slotW = w / 2f
        val pad = 7f
        val diameter = max(16f, min(slotW - pad * 2f, h - pad * 2f))

        drawSingleDial(
            cx = slotW * 0.5f,
            cy = h * 0.5f,
            diameter = diameter,
            progress = leftProgress,
            valueText = leftValue,
            label = leftLabel,
            strokeWidthDp = strokeWidthDp,
            baseColor = baseColor,
        )
        drawSingleDial(
            cx = slotW * 1.5f,
            cy = h * 0.5f,
            diameter = diameter,
            progress = rightProgress,
            valueText = rightValue,
            label = rightLabel,
            strokeWidthDp = strokeWidthDp,
            baseColor = baseColor,
        )
    }

    /**
     * Renders a 2x1 wide capsule progress bar graphic with title, bold value, and optional subtitle.
     */
    fun renderCapsuleBarBitmap(
        context: Context,
        sizeDp: OneLockWidgetDpSize = OneLockWidgetDpSize(
            OneLockWidgetSize.Small2x1.defaultWidthDp,
            OneLockWidgetSize.Small2x1.defaultHeightDp,
        ),
        title: String,
        valueText: String,
        progress: Float,
        subtitle: String? = null,
        barHeightDp: Float = 6.5f,
        baseColor: Int = Color.WHITE,
    ): Bitmap = renderMonotoneBitmap(context, sizeDp) { w, h ->
        val padX = 10f
        val hasSubtitle = !subtitle.isNullOrBlank()
        val headerY = if (hasSubtitle) h * 0.30f else h * 0.37f
        val barY = if (hasSubtitle) h * 0.55f else h * 0.65f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.SECONDARY_ALPHA, baseColor)
            textAlign = Paint.Align.LEFT
            typeface = createOneWidgetTypeface(bold = false)
            textSize = 10f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.PRIMARY_ALPHA, baseColor)
            textAlign = Paint.Align.RIGHT
            typeface = createOneWidgetTypeface(bold = true)
            textSize = 12f
        }

        drawText(title, padX, headerY, titlePaint)
        drawText(valueText, w - padX, headerY, valuePaint)

        val halfBar = barHeightDp / 2f
        val lineStart = padX + halfBar
        val lineEnd = max(lineStart, w - padX - halfBar)

        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = barHeightDp
        }
        // Track
        barPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.TRACK_ALPHA, baseColor)
        drawLine(lineStart, barY, lineEnd, barY, barPaint)

        // Progress fill
        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0.001f) {
            barPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.PRIMARY_ALPHA, baseColor)
            val fillEnd = lineStart + (lineEnd - lineStart) * clamped
            drawLine(lineStart, barY, fillEnd, barY, barPaint)
        }

        if (!subtitle.isNullOrBlank()) {
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.SECONDARY_ALPHA, baseColor)
                textAlign = Paint.Align.LEFT
                typeface = createOneWidgetTypeface(bold = false)
                textSize = 8.5f
            }
            drawText(subtitle, padX, h * 0.84f, subPaint)
        }
    }

    private fun Canvas.drawSingleDial(
        cx: Float,
        cy: Float,
        diameter: Float,
        progress: Float,
        valueText: String,
        label: String,
        strokeWidthDp: Float,
        baseColor: Int,
    ) {
        val r = diameter / 2f
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        val sweep = 260f
        val start = 90f + (360f - sweep) / 2f

        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = strokeWidthDp
        }
        arcPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.TRACK_ALPHA, baseColor)
        drawArc(oval, start, sweep, false, arcPaint)

        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0.001f) {
            arcPaint.color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.PRIMARY_ALPHA, baseColor)
            drawArc(oval, start, sweep * clamped, false, arcPaint)
        }

        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.PRIMARY_ALPHA, baseColor)
            textAlign = Paint.Align.CENTER
            typeface = createOneWidgetTypeface(bold = true)
            textSize = (diameter * 0.26f).coerceIn(8.5f, 13f)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OneLockWidgetTone.monotoneColor(OneLockWidgetTone.SECONDARY_ALPHA, baseColor)
            textAlign = Paint.Align.CENTER
            typeface = createOneWidgetTypeface(bold = false)
            textSize = (diameter * 0.165f).coerceIn(6.5f, 9f)
        }
        drawCenteredText(valueText, cx, cy - 1.5f, valuePaint)
        drawCenteredText(label, cx, cy + r - 2f, labelPaint)
    }

    private fun Canvas.drawCenteredText(
        text: String,
        cx: Float,
        cy: Float,
        paint: Paint,
    ) {
        val fm = paint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        drawText(text, cx, baseline, paint)
    }

    private fun createOneWidgetTypeface(bold: Boolean): Typeface = Typeface.create(
        "sec",
        if (bold) Typeface.BOLD else Typeface.NORMAL,
    )
}
