package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * One UI 9 vertical fast-index scrollbar (as seen in Samsung Music & Contacts).
 *
 * Place inside a `Box` wrapping your list. Dragging or tapping emits the corresponding
 * section index via [onSelectIndex] and shows a centered circular preview bubble.
 */
@Composable
fun OneIndexScrollBar(
    sections: List<String>,
    onSelectIndex: (index: Int, label: String) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    showPreviewBubble: Boolean = true,
) {
    if (sections.isEmpty()) return
    val colors = OneTheme.colors
    val haptics = OneTheme.haptics
    val currentOnSelect by rememberUpdatedState(onSelectIndex)
    var heightPx by remember { mutableIntStateOf(1) }
    var activeDragIndex by remember { mutableStateOf<Int?>(null) }

    fun indexForY(y: Float): Int {
        val ratio = (y / heightPx.coerceAtLeast(1)).coerceIn(0f, 0.9999f)
        return (ratio * sections.size).toInt().coerceIn(0, sections.lastIndex)
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Right-aligned vertical pill track
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .width(22.dp)
                .clip(CircleShape)
                .background(
                    if (OneTheme.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                )
                .padding(vertical = 8.dp)
                .onSizeChanged { heightPx = it.height }
                .pointerInput(sections) {
                    detectTapGestures { offset ->
                        val idx = indexForY(offset.y)
                        haptics.segmentTick()
                        currentOnSelect(idx, sections[idx])
                    }
                }
                .pointerInput(sections) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            val idx = indexForY(offset.y)
                            activeDragIndex = idx
                            haptics.segmentTick()
                            currentOnSelect(idx, sections[idx])
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val idx = indexForY(change.position.y)
                            if (activeDragIndex != idx) {
                                activeDragIndex = idx
                                haptics.segmentTick()
                                currentOnSelect(idx, sections[idx])
                            }
                        },
                        onDragEnd = { activeDragIndex = null },
                        onDragCancel = { activeDragIndex = null },
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            sections.forEachIndexed { idx, label ->
                val isCurrent = activeDragIndex == idx || (activeDragIndex == null && selectedIndex == idx)
                Text(
                    text = label,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrent) colors.primary else colors.textSecondary,
                )
            }
        }

        // Centered preview bubble while scrubbing
        val previewLabel = activeDragIndex?.let { sections.getOrNull(it) }
        AnimatedVisibility(
            visible = showPreviewBubble && previewLabel != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            OneFloatingSurface(
                modifier = Modifier.size(68.dp),
                shape = CircleShape,
                containerColor = colors.surfaceFloating,
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = previewLabel.orEmpty(),
                        style = OneTheme.typography.aboutTitle,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}
