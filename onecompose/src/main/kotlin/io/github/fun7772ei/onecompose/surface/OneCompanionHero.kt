package io.github.fun7772ei.onecompose.surface

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * State descriptor for a circular arc gauge inside [OneDeviceHeroSection] or standalone [OneArcGauge].
 */
@Immutable
data class OneDeviceGaugeItem(
    val id: String,
    val label: String,
    val valueText: String,
    val progress: Float,
    val icon: ImageVector,
    val accentColor: Color? = null,
    val contentDescription: String? = null,
)

/**
 * One UI 9 open-bottom (`240°` sweep) horseshoe arc gauge with centered icon and label/value caption
 * beneath (measured from One UI 9.0 companion device hero gauges: `50.dp` outer size, `7.5.dp` stroke).
 */
@Composable
fun OneArcGauge(
    label: String,
    valueText: String,
    progress: Float,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    gaugeSize: Dp = OneTheme.dimens.deviceHeroGaugeSize,
    strokeWidth: Dp = OneTheme.dimens.deviceHeroGaugeStrokeWidth,
    activeColor: Color = OneTheme.colors.success,
    trackColor: Color = OneTheme.colors.tonalContainer.copy(alpha = if (OneTheme.isDark) 0.55f else 0.72f),
    iconTint: Color = OneTheme.colors.iconPrimary,
    contentDescription: String? = "$label $valueText",
    onClick: (() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val clampedProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = OneMotion.smoothSpring(),
        label = "oneArcGaugeProgress",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val clickMod = if (onClick != null) {
        Modifier
            .onePressableScale(interactionSource = interactionSource, pressedScale = 0.94f)
            .clip(OneTheme.shapes.medium)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(clickMod)
            .semantics(mergeDescendants = true) {
                if (!contentDescription.isNullOrEmpty()) {
                    this.contentDescription = contentDescription
                }
            }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(gaugeSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = strokeWidth.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                val topLeft = Offset(inset, inset)
                val sweep = 240f
                val startAngle = 150f

                drawArc(
                    color = trackColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )

                if (animatedProgress > 0.005f) {
                    drawArc(
                        color = activeColor,
                        startAngle = startAngle,
                        sweepAngle = sweep * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size((gaugeSize * 0.44f).coerceAtLeast(18.dp)),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.textPrimary)) {
                    append(label)
                }
                if (valueText.isNotEmpty()) {
                    append(" ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = colors.textPrimary)) {
                        append(valueText)
                    }
                }
            },
            style = OneTheme.typography.itemSummary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * State-hoisted One UI 9 companion device / sensor hero header with:
 * - Soft ambient radial glow behind the visual slot (fading seamlessly into [OneColors.background])
 * - Centered caller-provided [visual] slot (device graphic, sensor illustration, avatar, etc.)
 * - Horizontal row of multi-item [OneArcGauge] status indicators
 *
 * When placed inside [OneScaffold] as the first item, pass `headerContainerColor = Color.Transparent`
 * on [OneScaffold] so the ambient glow extends smoothly behind the top bar without a horizontal seam.
 */
@Composable
fun OneDeviceHeroSection(
    gauges: List<OneDeviceGaugeItem>,
    modifier: Modifier = Modifier,
    topContentPadding: Dp = 0.dp,
    ambientGlowColor: Color = OneTheme.colors.primary,
    showAmbientGlow: Boolean = true,
    onGaugeClick: ((OneDeviceGaugeItem) -> Unit)? = null,
    statusContent: (@Composable () -> Unit)? = null,
    visual: @Composable () -> Unit,
) {
    val colors = OneTheme.colors
    val isDark = OneTheme.isDark
    val glowAlpha = if (isDark) 0.17f else 0.18f

    val glowModifier = if (showAmbientGlow) {
        Modifier.drawBehind {
            val center = Offset(size.width / 2f, size.height * 0.45f)
            val radius = (size.width * 0.72f).coerceAtLeast(1f)
            drawRect(
                brush = Brush.radialGradient(
                    0.0f to ambientGlowColor.copy(alpha = glowAlpha),
                    0.55f to ambientGlowColor.copy(alpha = glowAlpha * 0.42f),
                    1.0f to Color.Transparent,
                    center = center,
                    radius = radius,
                ),
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(glowModifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topContentPadding + 8.dp, bottom = 14.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                visual()
            }

            if (statusContent != null) {
                Spacer(modifier = Modifier.height(10.dp))
                statusContent()
            }

            if (gauges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                val compactCluster = gauges.size <= 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (compactCluster) {
                        Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
                    } else {
                        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    },
                    verticalAlignment = Alignment.Top,
                ) {
                    gauges.forEach { gauge ->
                        OneArcGauge(
                            label = gauge.label,
                            valueText = gauge.valueText,
                            progress = gauge.progress,
                            icon = gauge.icon,
                            activeColor = gauge.accentColor ?: colors.success,
                            contentDescription = gauge.contentDescription ?: "${gauge.label} ${gauge.valueText}",
                            onClick = if (onGaugeClick != null) {
                                { onGaugeClick(gauge) }
                            } else {
                                null
                            },
                            modifier = if (compactCluster) Modifier.width(122.dp) else Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
