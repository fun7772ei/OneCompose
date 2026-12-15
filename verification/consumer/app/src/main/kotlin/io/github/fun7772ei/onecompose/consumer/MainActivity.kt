package io.github.fun7772ei.onecompose.consumer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsScreen
import io.github.fun7772ei.onecompose.settings.OneSettingsSwitchItem
import io.github.fun7772ei.onecompose.theme.OneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var enabled by remember { mutableStateOf(true) }
            OneTheme {
                OneSettingsScreen(title = "Consumer Check") {
                    OneSettingsGroup(title = "Verification") {
                        item("toggle") {
                            OneSettingsSwitchItem(
                                title = "OneCompose published AAR",
                                checked = enabled,
                                onCheckedChange = { enabled = it },
                            )
                        }
                    }
                }
            }
        }
    }
}
