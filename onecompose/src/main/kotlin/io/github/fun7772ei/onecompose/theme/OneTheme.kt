package io.github.fun7772ei.onecompose.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

val LocalOneColors = staticCompositionLocalOf { oneLightColors() }
val LocalOneTypography = staticCompositionLocalOf { oneTypography() }
val LocalOneShapes = staticCompositionLocalOf { OneShapes() }
val LocalOneDimens = staticCompositionLocalOf { OneDimens() }
val LocalOneFonts = staticCompositionLocalOf { OneFonts() }

/**
 * Access current OneCompose design tokens from any composable inside [OneTheme].
 */
object OneTheme {
    val colors: OneColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOneColors.current

    val typography: OneTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalOneTypography.current

    val shapes: OneShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalOneShapes.current

    val dimens: OneDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalOneDimens.current

    val fonts: OneFonts
        @Composable
        @ReadOnlyComposable
        get() = LocalOneFonts.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalOneColors.current.isDark

    val blurEnabled: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalOneBlurEnabled.current

    val hapticsEnabled: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalOneHapticsEnabled.current

    val haptics: OneHaptics
        @Composable
        @ReadOnlyComposable
        get() = LocalOneHaptics.current
}

/**
 * Root theme composable for OneCompose.
 *
 * State-hoisted: theme preferences (dark mode, dynamic color, fonts, blur, haptics) are controlled by the host app.
 *
 * @param darkTheme Whether to render the AMOLED One UI 9 dark palette. Defaults to system setting.
 * @param dynamicColor When true (Android 12+), adapts accent and subtle surface tints to the device wallpaper
 *   while preserving One UI 9's `#010101` dark canvas and `#FCFCFC` light cards. Defaults to false
 *   (classic One UI blue & neutral palette).
 * @param fonts Optional external [FontFamily] overrides per role. No proprietary fonts are bundled.
 * @param colors Optional full [OneColors] override. When null, derived from [darkTheme] and [dynamicColor].
 * @param shapes Optional [OneShapes] override.
 * @param dimens Optional [OneDimens] override.
 * @param blurEnabled Enables real-time `RenderEffect` / Window blur on floating bars, menus, dialogs,
 *   sheets, and drawers (with automatic fallback on Power Save or disabled system blurs). Defaults to true.
 * @param hapticsEnabled Enables One UI 9 calibrated haptic feedback on interactive controls. Defaults to true.
 * @param useDeviceFont When true and [fonts] leaves a role unspecified, resolves the system One UI font
 *   (`DeviceFontFamilyName("sec")`) with safe fallback to [FontFamily.Default]. Defaults to true.
 */
@Composable
fun OneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    fonts: OneFonts = OneFonts(),
    colors: OneColors? = null,
    shapes: OneShapes = OneShapes(),
    dimens: OneDimens = OneDimens(),
    blurEnabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    useDeviceFont: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val resolvedColors = colors ?: remember(darkTheme, dynamicColor, context) {
        when {
            dynamicColor && darkTheme -> oneDynamicDarkColors(context)
            dynamicColor && !darkTheme -> oneDynamicLightColors(context)
            darkTheme -> oneDarkColors()
            else -> oneLightColors()
        }
    }
    val resolvedFonts = remember(fonts, useDeviceFont) {
        if (!useDeviceFont) {
            fonts
        } else {
            val deviceFont = oneDeviceFontFamily()
            OneFonts(
                display = fonts.display ?: deviceFont,
                title = fonts.title ?: deviceFont,
                body = fonts.body ?: deviceFont,
            )
        }
    }
    val resolvedTypography = remember(resolvedFonts) { oneTypography(resolvedFonts) }
    val materialColors = remember(resolvedColors) { resolvedColors.toMaterialColorScheme() }
    val materialTypography = remember(resolvedTypography) { resolvedTypography.toMaterialTypography() }
    val materialShapes = remember(shapes) { shapes.toMaterialShapes() }
    val oneRipple = remember(darkTheme) {
        ripple(
            color = if (darkTheme) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
        )
    }
    val haptics = rememberOneHaptics(enabled = hapticsEnabled)
    val composeHaptics = LocalHapticFeedback.current
    val resolvedComposeHaptics = remember(hapticsEnabled, haptics, composeHaptics) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (!hapticsEnabled) return
                when (hapticFeedbackType) {
                    HapticFeedbackType.LongPress -> haptics.longPress()
                    HapticFeedbackType.TextHandleMove -> haptics.tick()
                    else -> composeHaptics.performHapticFeedback(hapticFeedbackType)
                }
            }
        }
    }
    val backdropController = remember { OneBackdropController() }

    // Preserve caller subtree state across theme toggles.
    val currentContent = rememberUpdatedState(content)
    val stableContent = remember { movableContentOf { currentContent.value() } }

    CompositionLocalProvider(
        LocalOneColors provides resolvedColors,
        LocalOneTypography provides resolvedTypography,
        LocalOneShapes provides shapes,
        LocalOneDimens provides dimens,
        LocalOneFonts provides resolvedFonts,
        LocalOneBlurEnabled provides blurEnabled,
        LocalOneHapticsEnabled provides hapticsEnabled,
        LocalOneHaptics provides haptics,
        LocalHapticFeedback provides resolvedComposeHaptics,
        LocalOneBackdropController provides backdropController,
        LocalIndication provides oneRipple,
        LocalContentColor provides resolvedColors.textPrimary,
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = materialTypography,
            shapes = materialShapes,
            content = stableContent,
        )
    }
}
