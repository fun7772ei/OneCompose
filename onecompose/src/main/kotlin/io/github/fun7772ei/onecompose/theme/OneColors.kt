package io.github.fun7772ei.onecompose.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Semantic color palette for OneCompose, calibrated from One UI 9.0 Light & Dark surfaces.
 */
@Immutable
data class OneColors(
    val isDark: Boolean,

    // Core canvas & layered surfaces
    val background: Color,
    val surfaceCard: Color,
    val surfaceCardPressed: Color,
    val surfaceFloating: Color,
    val surfaceDialog: Color,
    val surfacePopup: Color,

    // Accent & containers
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val tonalContainer: Color,
    val onTonalContainer: Color,
    val selectedPill: Color,

    // Typography & icons
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textDisabled: Color,
    val headerTitle: Color,
    val iconPrimary: Color,
    val iconSecondary: Color,
    val iconAccent: Color,

    // Lines & borders
    val divider: Color,
    val verticalDivider: Color,
    val floatingBorder: Color,
    val controlOutline: Color,

    // Control-specific tokens
    val switchTrackOff: Color,
    val switchThumb: Color,
    val sliderTrackInactive: Color,
    val sliderThumbInner: Color,
    val scrim: Color,

    // Semantic statuses
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val notificationDot: Color,
    val success: Color,
    val warning: Color,
)

/** Standard One UI 9 Light palette (Samsung Blue & crisp neutral canvas/cards). */
fun oneLightColors(
    primary: Color = Color(0xFF357CFF),
): OneColors = OneColors(
    isDark = false,
    background = Color(0xFFF6F6F8),
    surfaceCard = Color(0xFFFCFCFC),
    surfaceCardPressed = Color(0xFFEBEBEF),
    surfaceFloating = Color(0xFFF9F9FB),
    surfaceDialog = Color(0xFFF5F5F7),
    surfacePopup = Color(0xFFFDFDFD),
    primary = primary,
    onPrimary = Color(0xFFFCFCFC),
    primaryContainer = lerp(Color(0xFFFFFFFF), primary, 0.14f),
    onPrimaryContainer = lerp(Color(0xFF000000), primary, 0.72f),
    tonalContainer = Color(0xFFE5E6EA),
    onTonalContainer = Color(0xFF010101),
    selectedPill = Color(0xFFE0E1E5),
    textPrimary = Color(0xFF010101),
    textSecondary = Color(0xFF636368),
    textTertiary = Color(0xFF7A7A80),
    textDisabled = Color(0xFFB5B5BA),
    headerTitle = Color(0xFF010101),
    iconPrimary = Color(0xFF1C1C1E),
    iconSecondary = Color(0xFF6E6E73),
    iconAccent = primary,
    divider = Color(0xFFE4E4E7),
    verticalDivider = Color(0xFFD6D6DA),
    floatingBorder = Color(0x0A000000),
    controlOutline = Color(0xFF8E8E93),
    switchTrackOff = Color(0xFFA3A3A7),
    switchThumb = Color(0xFFFCFCFC),
    sliderTrackInactive = lerp(Color(0xFFE5E6EA), primary, 0.22f),
    sliderThumbInner = Color(0xFFFCFCFC),
    scrim = Color(0x38000000),
    error = Color(0xFFD93829),
    onError = Color(0xFFFCFCFC),
    errorContainer = Color(0xFFFCE8E6),
    notificationDot = Color(0xFFE65B17),
    success = Color(0xFF1A9E65),
    warning = Color(0xFFF2B8B5),
)

/** Standard One UI 9 Dark palette (AMOLED true black canvas & elevated cards). */
fun oneDarkColors(
    primary: Color = Color(0xFF387AFF),
): OneColors = OneColors(
    isDark = true,
    background = Color(0xFF010101),
    surfaceCard = Color(0xFF17171A),
    surfaceCardPressed = Color(0xFF252529),
    surfaceFloating = Color(0xFF242428),
    surfaceDialog = Color(0xFF393939),
    surfacePopup = Color(0xFF26262A),
    primary = primary,
    onPrimary = Color(0xFFFCFCFC),
    primaryContainer = lerp(Color(0xFF101012), primary, 0.24f),
    onPrimaryContainer = lerp(Color(0xFFFFFFFF), primary, 0.55f),
    tonalContainer = Color(0xFF2E2E32),
    onTonalContainer = Color(0xFFFAFAFA),
    selectedPill = Color(0xFF3A3A3F),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFF9E9EA4),
    textTertiary = Color(0xFF84848A),
    textDisabled = Color(0xFF525257),
    headerTitle = Color(0xFFFAFAFA),
    iconPrimary = Color(0xFFFAFAFA),
    iconSecondary = Color(0xFF9E9EA4),
    iconAccent = primary,
    divider = Color(0xFF3A3A3D),
    verticalDivider = Color(0xFF48484C),
    floatingBorder = Color(0x0DFFFFFF),
    controlOutline = Color(0xFF7C7C82),
    switchTrackOff = Color(0xFF636368),
    switchThumb = Color(0xFFFCFCFC),
    sliderTrackInactive = lerp(Color(0xFF26262A), primary, 0.25f),
    sliderThumbInner = Color(0xFF17171A),
    scrim = Color(0x8C000000),
    error = Color(0xFFFF5B4D),
    onError = Color(0xFFFCFCFC),
    errorContainer = Color(0xFF4A1C19),
    notificationDot = Color(0xFFE65B17),
    success = Color(0xFF2ECC82),
    warning = Color(0xFFE8A8A5),
)

/**
 * Derives a One UI 9 calibrated dynamic color palette from Android 12+ wallpaper colors.
 *
 * Unlike stock Material 3 dynamic palettes, this preserves One UI 9's signature surface rules:
 * - Dark mode keeps an AMOLED `#010101` canvas with a subtle ~5.5% primary tint on cards.
 * - Light mode keeps `#FCFCFC` cards with a subtle ~4.5% primary tint on the canvas.
 */
fun oneDynamicLightColors(context: Context): OneColors {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return oneLightColors()
    val dyn = dynamicLightColorScheme(context)
    // One UI 9 Color Palette uses vivid mid-tone system accent (system_accent1_500) rather than muted M3 tone 40.
    val vividAccent = Color(context.getColor(android.R.color.system_accent1_500))
    val deepHeader = Color(context.getColor(android.R.color.system_accent1_700))
    val canvas = lerp(Color(0xFFF5F5F7), vividAccent, 0.055f)
    val tonal = lerp(Color(0xFFE3E5E8), vividAccent, 0.12f)
    return oneLightColors(primary = vividAccent).copy(
        background = canvas,
        surfaceCardPressed = lerp(Color(0xFFEAECEF), vividAccent, 0.06f),
        surfaceFloating = Color(0xFFF8F9FA),
        surfaceDialog = lerp(Color(0xFFF2F2F4), vividAccent, 0.03f),
        surfacePopup = Color(0xFFFDFDFD),
        onPrimary = if (vividAccent.luminance() > 0.62f) Color(0xFF010101) else Color(0xFFFCFCFC),
        primaryContainer = dyn.primaryContainer,
        onPrimaryContainer = dyn.onPrimaryContainer,
        tonalContainer = tonal,
        onTonalContainer = Color(0xFF010101),
        selectedPill = lerp(Color(0xFFDCDEDF), vividAccent, 0.06f),
        headerTitle = deepHeader,
        iconAccent = vividAccent,
        sliderTrackInactive = lerp(Color(0xFFE3E6EA), vividAccent, 0.25f),
    )
}

/**
 * Dark dynamic palette calibrated to One UI 9's AMOLED canvas and softly tinted card surfaces.
 */
fun oneDynamicDarkColors(context: Context): OneColors {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return oneDarkColors()
    val dyn = dynamicDarkColorScheme(context)
    // One UI 9 Dark Color Palette keeps accents crisp and bright without washing into pastel.
    val accent400 = Color(context.getColor(android.R.color.system_accent1_400))
    val accent300 = Color(context.getColor(android.R.color.system_accent1_300))
    val vividAccent = lerp(accent400, accent300, 0.25f)
    val card = lerp(Color(0xFF17171A), vividAccent, 0.075f)
    val floating = lerp(Color(0xFF232527), vividAccent, 0.055f)
    val tonal = lerp(Color(0xFF2A2D30), vividAccent, 0.22f)
    return oneDarkColors(primary = vividAccent).copy(
        background = Color(0xFF010101),
        surfaceCard = card,
        surfaceCardPressed = lerp(card, Color.White, 0.07f),
        surfaceFloating = floating,
        surfaceDialog = Color(0xFF393939),
        surfacePopup = lerp(Color(0xFF252428), vividAccent, 0.04f),
        onPrimary = if (vividAccent.luminance() > 0.62f) Color(0xFF010101) else Color(0xFFFCFCFC),
        primaryContainer = dyn.primaryContainer,
        onPrimaryContainer = dyn.onPrimaryContainer,
        tonalContainer = tonal,
        onTonalContainer = Color(0xFFFAFAFA),
        selectedPill = lerp(Color(0xFF383C3E), vividAccent, 0.08f),
        headerTitle = vividAccent,
        iconAccent = vividAccent,
        sliderTrackInactive = lerp(card, vividAccent, 0.26f),
        sliderThumbInner = lerp(Color(0xFF0B0E0D), card, 0.65f),
    )
}

internal fun OneColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = tonalContainer,
        onSecondaryContainer = onTonalContainer,
        background = background,
        onBackground = textPrimary,
        surface = surfaceCard,
        onSurface = textPrimary,
        surfaceVariant = surfaceFloating,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = background,
        surfaceContainerLow = surfaceCard,
        surfaceContainer = surfaceCard,
        surfaceContainerHigh = surfaceFloating,
        surfaceContainerHighest = surfaceDialog,
        outline = controlOutline,
        outlineVariant = divider,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        scrim = scrim,
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = tonalContainer,
        onSecondaryContainer = onTonalContainer,
        background = background,
        onBackground = textPrimary,
        surface = surfaceCard,
        onSurface = textPrimary,
        surfaceVariant = surfaceFloating,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = surfaceCard,
        surfaceContainerLow = background,
        surfaceContainer = surfaceCard,
        surfaceContainerHigh = surfaceFloating,
        surfaceContainerHighest = tonalContainer,
        outline = controlOutline,
        outlineVariant = divider,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        scrim = scrim,
    )
}
