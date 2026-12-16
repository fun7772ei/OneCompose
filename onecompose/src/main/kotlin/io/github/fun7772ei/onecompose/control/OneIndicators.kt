package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * One UI notification / count badge.
 * Pass `text = null` for a compact 7.dp notification dot, or a short count such as `"3"` / `"N"`.
 */
@Composable
fun OneBadge(
    modifier: Modifier = Modifier,
    text: String? = null,
    containerColor: Color = if (text == null) OneTheme.colors.notificationDot else OneTheme.colors.notificationDot,
    contentColor: Color = OneTheme.colors.onError,
) {
    if (text == null) {
        Box(
            modifier = modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(containerColor),
        )
    } else {
        val horizontalPadding = if (text.length <= 1) 4.dp else 6.dp
        val minSize = if (text.length <= 1) 17.dp else 18.dp
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = minSize, minHeight = minSize)
                .clip(CircleShape)
                .background(containerColor)
                .padding(horizontal = horizontalPadding, vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = OneTheme.typography.badge,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

/**
 * One UI 9 signature 4-dot rotating loading indicator (as seen on Galaxy About & Settings screens).
 */
@Composable
fun OneDotProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    primaryColor: Color = OneTheme.colors.primary,
    secondaryColor: Color = if (primaryColor.green > primaryColor.blue + 0.1f) {
        Color(0xFF357CFF)
    } else {
        OneTheme.colors.success
    },
) {
    val transition = rememberInfiniteTransition(label = "oneDotProgress")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "oneDotAngle",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "oneDotPulse",
    )

    val dotColors = listOf(
        primaryColor,
        lerp(primaryColor, secondaryColor, 0.55f),
        secondaryColor,
        lerp(secondaryColor, primaryColor, 0.35f).copy(alpha = 0.72f),
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val orbitRadius = this.size.minDimension * (0.28f + 0.05f * sin(pulse))
        val dotRadius = this.size.minDimension * 0.165f

        for (i in 0 until 4) {
            val thetaRad = (angle + i * 90f) * (PI / 180.0)
            val dx = (cos(thetaRad) * orbitRadius).toFloat()
            val dy = (sin(thetaRad) * orbitRadius).toFloat()
            drawCircle(
                color = dotColors[i],
                radius = dotRadius,
                center = Offset(center.x + dx, center.y + dy),
            )
        }
    }
}

/**
 * Clean One UI rounded linear progress bar (`6.dp` capsule track).
 */
@Composable
fun OneLinearProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    color: Color = OneTheme.colors.primary,
    trackColor: Color = OneTheme.colors.sliderTrackInactive,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = corner)
        if (clamped > 0f) {
            drawRoundRect(
                color = color,
                size = Size(size.width * clamped, size.height),
                cornerRadius = corner,
            )
        }
    }
}

/**
 * Determinate circular progress ring with rounded caps.
 */
@Composable
fun OneCircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    strokeWidth: Dp = 3.5.dp,
    color: Color = OneTheme.colors.primary,
    trackColor: Color = OneTheme.colors.sliderTrackInactive,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * clamped,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}
