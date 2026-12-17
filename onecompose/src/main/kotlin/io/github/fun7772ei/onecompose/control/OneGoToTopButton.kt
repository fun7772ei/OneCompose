package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 signature circular Go-To-Top (`^`) floating button measured directly from
 * One UI 9.0 Gallery (`com.sec.android.gallery3d`):
 * - `40.dp` diameter (`105 px @ 420 dpi`) elevated floating circle
 * - Centered horizontally above the floating bottom navigation bar with an `8.dp` vertical gap
 * - Fades smoothly in place without translating (`fadeIn` / `fadeOut`), hiding simultaneously
 *   with the floating bottom bar on fast downward scroll and auto-fading ~1.5 s after scroll idle
 */
@Composable
fun OneGoToTopButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "先頭へ戻る",
    size: Dp = OneTheme.dimens.goToTopButtonSize,
    containerColor: Color = OneTheme.colors.surfaceFloating,
    contentColor: Color = OneTheme.colors.iconPrimary,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 200, easing = OneMotion.EaseOut)),
        exit = fadeOut(animationSpec = tween(durationMillis = 140, easing = OneMotion.EaseOut)),
    ) {
        OneFloatingSurface(
            modifier = Modifier
                .size(size)
                .onePressableScale(
                    interactionSource = interactionSource,
                    pressedScale = 0.90f,
                ),
            shape = CircleShape,
            containerColor = containerColor,
            contentColor = contentColor,
            shadowElevation = if (OneTheme.isDark) 10.dp else 8.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.foundation.LocalIndication.current,
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics {
                        this.contentDescription = contentDescription
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OneIcons.GoToTop,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
