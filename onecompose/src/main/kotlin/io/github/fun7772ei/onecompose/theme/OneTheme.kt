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
import androidx.compose.ui.platform.LocalContext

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
}

/**
 * Root theme composable for OneCompose.
 *
 * State-hoisted: theme preferences (dark mode, dynamic color, fonts) are controlled by the host app.
 *
 * @param darkTheme Whether to render the AMOLED One UI 9 dark palette. Defaults to system setting.
 * @param dynamicColor When true (Android 12+), adapts accent and subtle surface tints to the device wallpaper
 *   while preserving One UI 9's `#010101` dark canvas and `#FCFCFC` light cards. Defaults to false
 *   (classic One UI blue & neutral palette).
 * @param fonts Optional external [FontFamily] overrides per role. No proprietary fonts are bundled.
 * @param colors Optional full [OneColors] override. When null, derived from [darkTheme] and [dynamicColor].
 * @param shapes Optional [OneShapes] override.
 * @param dimens Optional [OneDimens] override.
 */
@Composable
fun OneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    fonts: OneFonts = OneFonts(),
    colors: OneColors? = null,
    shapes: OneShapes = OneShapes(),
    dimens: OneDimens = OneDimens(),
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
    val resolvedTypography = remember(fonts) { oneTypography(fonts) }
    val materialColors = remember(resolvedColors) { resolvedColors.toMaterialColorScheme() }
    val materialTypography = remember(resolvedTypography) { resolvedTypography.toMaterialTypography() }
    val materialShapes = remember(shapes) { shapes.toMaterialShapes() }
    val oneRipple = remember(darkTheme) {
        ripple(
            color = if (darkTheme) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
        )
    }

    // Preserve caller subtree state across theme toggles.
    val currentContent = rememberUpdatedState(content)
    val stableContent = remember { movableContentOf { currentContent.value() } }

    CompositionLocalProvider(
        LocalOneColors provides resolvedColors,
        LocalOneTypography provides resolvedTypography,
        LocalOneShapes provides shapes,
        LocalOneDimens provides dimens,
        LocalOneFonts provides fonts,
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
