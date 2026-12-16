package io.github.fun7772ei.onecompose.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Resolves the device's One UI system font family (`sec`) via Jetpack Compose's public
 * [DeviceFontFamilyName] API (falls back automatically to system sans-serif on non-Samsung devices).
 * Bundles zero proprietary `.ttf`/`.otf` assets.
 */
fun oneDeviceFontFamily(): FontFamily = FontFamily(
    Font(DeviceFontFamilyName("sec"), FontWeight.Light, FontStyle.Normal),
    Font(DeviceFontFamilyName("sec"), FontWeight.Normal, FontStyle.Normal),
    Font(DeviceFontFamilyName("sec"), FontWeight.Medium, FontStyle.Normal),
    Font(DeviceFontFamilyName("sec"), FontWeight.SemiBold, FontStyle.Normal),
    Font(DeviceFontFamilyName("sec"), FontWeight.Bold, FontStyle.Normal),
)

/**
 * Optional host-provided font families.
 *
 * OneCompose intentionally bundles no proprietary fonts (such as SamsungOne).
 * Supply your own [FontFamily] per semantic role, or leave null to use the system default.
 */
@Immutable
data class OneFonts(
    /** Expanded collapsing header titles and About screen app names. */
    val display: FontFamily? = null,
    /** Compact top bar titles, dialog titles, and emphasized section titles. */
    val title: FontFamily? = null,
    /** List items, summaries, buttons, tabs, and general UI copy. */
    val body: FontFamily? = null,
)

/**
 * Typography scale calibrated from One UI 9.0 (normalized to 1.0x font scale).
 */
@Immutable
data class OneTypography(
    val displayTitle: TextStyle,
    val displaySubtitle: TextStyle,
    val aboutTitle: TextStyle,
    val topBarTitle: TextStyle,
    val dialogTitle: TextStyle,
    val cardTitle: TextStyle,
    val itemTitle: TextStyle,
    val body: TextStyle,
    val itemSummary: TextStyle,
    val sectionHeader: TextStyle,
    val footer: TextStyle,
    val button: TextStyle,
    val tab: TextStyle,
    val bottomBarLabel: TextStyle,
    val badge: TextStyle,
)

fun oneTypography(fonts: OneFonts = OneFonts()): OneTypography {
    val displayFamily = fonts.display ?: FontFamily.Default
    val titleFamily = fonts.title ?: fonts.display ?: FontFamily.Default
    val bodyFamily = fonts.body ?: FontFamily.Default

    return OneTypography(
        displayTitle = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 33.sp,
            lineHeight = 41.sp,
            letterSpacing = (-0.4).sp,
        ),
        displaySubtitle = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        aboutTitle = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.3).sp,
        ),
        topBarTitle = TextStyle(
            fontFamily = titleFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = (-0.15).sp,
        ),
        dialogTitle = TextStyle(
            fontFamily = titleFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
        ),
        cardTitle = TextStyle(
            fontFamily = titleFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        ),
        itemTitle = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 17.sp,
            lineHeight = 22.sp,
        ),
        body = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        ),
        itemSummary = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        sectionHeader = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        footer = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        ),
        button = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        ),
        tab = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
        ),
        bottomBarLabel = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            lineHeight = 13.sp,
        ),
        badge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
    )
}

internal fun OneTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = displayTitle,
    displayMedium = aboutTitle,
    displaySmall = aboutTitle,
    headlineLarge = aboutTitle,
    headlineMedium = topBarTitle,
    headlineSmall = dialogTitle,
    titleLarge = topBarTitle,
    titleMedium = dialogTitle,
    titleSmall = cardTitle,
    bodyLarge = itemTitle,
    bodyMedium = body,
    bodySmall = itemSummary,
    labelLarge = button,
    labelMedium = sectionHeader,
    labelSmall = bottomBarLabel,
)
