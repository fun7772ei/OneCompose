package io.github.fun7772ei.onecompose.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OneThemeTokensTest {

    @Test
    fun lightPalette_matchesOneUi9CalibratedDefaults() {
        val light = oneLightColors()
        assertFalse(light.isDark)
        assertEquals(Color(0xFF357CFF), light.primary)
        assertEquals(Color(0xFFF6F6F8), light.background)
        assertEquals(Color(0xFFFCFCFC), light.surfaceCard)
        assertEquals(Color(0xFFE65B17), light.notificationDot)
    }

    @Test
    fun darkPalette_usesTrueBlackCanvasAndCalibratedSamsungBlue() {
        val dark = oneDarkColors()
        assertTrue(dark.isDark)
        assertEquals(Color(0xFF387AFF), dark.primary)
        assertEquals(Color(0xFF010101), dark.background)
        assertEquals(Color(0xFF17171A), dark.surfaceCard)
        assertEquals(Color(0xFF393939), dark.surfaceDialog)
        assertEquals(Color(0xFFE65B17), dark.notificationDot)
    }

    @Test
    fun materialColorSchemeBridge_preservesCoreRoles() {
        val dark = oneDarkColors()
        val m3 = dark.toMaterialColorScheme()
        assertEquals(dark.primary, m3.primary)
        assertEquals(dark.background, m3.background)
        assertEquals(dark.surfaceCard, m3.surface)
        assertEquals(dark.error, m3.error)
    }

    @Test
    fun fonts_applyRoleOverridesWithoutBundledFonts() {
        val defaultTypo = oneTypography()
        assertEquals(androidx.compose.ui.text.font.FontFamily.Default, defaultTypo.displayTitle.fontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Default, defaultTypo.itemTitle.fontFamily)

        val customTypo = oneTypography(
            OneFonts(
                display = androidx.compose.ui.text.font.FontFamily.Serif,
                body = androidx.compose.ui.text.font.FontFamily.Monospace,
            ),
        )
        assertEquals(androidx.compose.ui.text.font.FontFamily.Serif, customTypo.displayTitle.fontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Serif, customTypo.topBarTitle.fontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Monospace, customTypo.itemTitle.fontFamily)
    }
}
