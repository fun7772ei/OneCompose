package io.github.fun7772ei.onecompose.catalog

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import io.github.fun7772ei.onecompose.theme.OneFonts
import io.github.fun7772ei.onecompose.theme.OneTheme

enum class CatalogThemeMode { System, Light, Dark }
enum class CatalogFontMode { System, SerifTitles, Monospace }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialScreen = intent?.getStringExtra("screen") ?: "home"
        val initialTheme = when (intent?.getStringExtra("theme")) {
            "light" -> CatalogThemeMode.Light
            "dark" -> CatalogThemeMode.Dark
            else -> CatalogThemeMode.System
        }
        val initialDynamic = intent?.getBooleanExtra("dynamic", false) ?: false

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(initialTheme) }
            var dynamicColor by rememberSaveable { mutableStateOf(initialDynamic) }
            var fontMode by rememberSaveable { mutableStateOf(CatalogFontMode.System) }
            var blurEnabled by rememberSaveable { mutableStateOf(true) }
            var hapticsEnabled by rememberSaveable { mutableStateOf(true) }

            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                CatalogThemeMode.System -> systemDark
                CatalogThemeMode.Light -> false
                CatalogThemeMode.Dark -> true
            }

            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val fonts = when (fontMode) {
                CatalogFontMode.System -> OneFonts()
                CatalogFontMode.SerifTitles -> OneFonts(display = FontFamily.Serif, title = FontFamily.Serif)
                CatalogFontMode.Monospace -> OneFonts(
                    display = FontFamily.Monospace,
                    title = FontFamily.Monospace,
                    body = FontFamily.Monospace,
                )
            }

            OneTheme(
                darkTheme = darkTheme,
                dynamicColor = dynamicColor,
                fonts = fonts,
                blurEnabled = blurEnabled,
                hapticsEnabled = hapticsEnabled,
            ) {
                CatalogApp(
                    initialScreen = initialScreen,
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = { dynamicColor = it },
                    fontMode = fontMode,
                    onFontModeChange = { fontMode = it },
                    blurEnabled = blurEnabled,
                    onBlurEnabledChange = { blurEnabled = it },
                    hapticsEnabled = hapticsEnabled,
                    onHapticsEnabledChange = { hapticsEnabled = it },
                )
            }
        }
    }
}
