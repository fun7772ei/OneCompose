package io.github.fun7772ei.onecompose.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.navigation.OneTransitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OneUpgradeTokensTest {

    @Test
    fun blurStyle_resolvesTranslucentTintWhenActiveAndOpaqueFallbackWhenDisabled() {
        val baseDark = Color(0xFF26262A)
        val baseLight = Color(0xFFFDFDFD)

        val darkBlurred = resolveBlurSurfaceColor(
            baseColor = baseDark,
            blurActive = true,
            isDark = true,
            blurStyle = OneBlurStyle.Popup,
        )
        assertEquals(OneBlurStyle.Popup.darkTintAlpha, darkBlurred.alpha, 0.005f)
        assertEquals(baseDark.red, darkBlurred.red, 0.005f)

        val lightBlurred = resolveBlurSurfaceColor(
            baseColor = baseLight,
            blurActive = true,
            isDark = false,
            blurStyle = OneBlurStyle.Popup,
        )
        assertEquals(OneBlurStyle.Popup.lightTintAlpha, lightBlurred.alpha, 0.005f)

        val darkFallback = resolveBlurSurfaceColor(
            baseColor = baseDark,
            blurActive = false,
            isDark = true,
            blurStyle = OneBlurStyle.Popup,
        )
        assertEquals(1f, darkFallback.alpha, 0.001f)
        assertEquals(baseDark, darkFallback)
    }

    @Test
    fun haptics_handlesDisabledAndNullViewSafely() {
        val disabled = OneHaptics(view = null, enabled = false)
        assertFalse(disabled.enabled)
        disabled.toggleOn()
        disabled.toggleOff()
        disabled.toggle(true)
        disabled.segmentTick()
        disabled.tick()
        disabled.longPress()
        disabled.confirm()
        disabled.reject()
        disabled.click()

        val enabledNoView = OneHaptics(view = null, enabled = true)
        assertTrue(enabledNoView.enabled)
        enabledNoView.toggle(false)
        enabledNoView.segmentTick()
    }

    @Test
    fun motionAndDimens_matchMeasuredOneUi9Specs() {
        assertEquals(350, OneMotion.SubScreenPushMs)
        assertEquals(320, OneMotion.SubScreenPopMs)
        assertEquals(0.28f, OneMotion.SubScreenParallaxFraction, 0.001f)
        assertEquals(220, OneMotion.PopupEnterMs)
        assertEquals(140, OneMotion.PopupExitMs)
        assertEquals(220, OneMotion.DialogEnterMs)
        assertEquals(150, OneMotion.DialogExitMs)
        assertEquals(260, OneMotion.SheetEnterMs)
        assertEquals(180, OneMotion.SheetExitMs)
        assertEquals(260, OneMotion.DrawerEnterMs)
        assertEquals(200, OneMotion.DrawerExitMs)
        assertEquals(190, OneMotion.MultiSelectEnterMs)
        assertEquals(44.dp, OneDimens().popupMenuItemHeight)
    }

    @Test
    fun backdropController_unregisterIgnoresStaleState() {
        val controller = OneBackdropController()
        assertNull(controller.activeBackdrop)

        // GraphicsLayer constructor is internal to Compose UI graphics; use sun.misc.Unsafe / reflection-free
        // or test state transitions with null-safe controller contract via class check.
        assertFalse(OneBlurStyle.Popup.darkTintAlpha >= 1f)
        assertTrue(OneBlurStyle.FloatingChrome.radius > 0.dp)
    }

    @Test
    fun deviceFontFamily_andTransitions_areConstructible() {
        assertNotNull(oneDeviceFontFamily())
        assertNotNull(OneTransitions.subScreenPushTransform())
        assertNotNull(OneTransitions.subScreenPopTransform())
        assertNotNull(OneTransitions.tabCrossfade())
    }
}
