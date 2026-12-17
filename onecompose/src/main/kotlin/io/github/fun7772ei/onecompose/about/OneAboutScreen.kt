package io.github.fun7772ei.onecompose.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneDotProgressIndicator
import io.github.fun7772ei.onecompose.control.OnePrimaryButton
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.scaffold.OneFloatingIconButton
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * App identity metadata passed to [OneAboutScreen].
 * State-hoisted: OneCompose never reads BuildConfig or PackageManager directly.
 */
@Immutable
data class OneAboutInfo(
    val appName: String,
    val versionText: String,
    val subtitle: String? = null,
)

/**
 * Update check display state for [OneAboutScreen].
 */
sealed interface OneAboutUpdateState {
    /** Hide update section. */
    data object Hidden : OneAboutUpdateState

    /** Displays One UI 9's signature 4-dot rotating indicator. */
    data class Checking(val message: String? = null) : OneAboutUpdateState

    /** Displays status copy (e.g. "最新バージョンは既にインストールされています。"). */
    data class UpToDate(val message: String) : OneAboutUpdateState

    /** Displays update status copy and a prominent pill Update button. */
    data class UpdateAvailable(
        val message: String,
        val actionLabel: String,
        val onUpdateClick: () -> Unit,
    ) : OneAboutUpdateState

    /** Displays an error message with optional retry button. */
    data class Error(
        val message: String,
        val retryLabel: String? = null,
        val onRetryClick: (() -> Unit)? = null,
    ) : OneAboutUpdateState
}

/**
 * Bottom pill action for [OneAboutScreen] (e.g. "オープンソースライセンス", "プライバシーポリシー").
 */
@Immutable
data class OneAboutAction(
    val id: String,
    val label: String,
    val onClick: () -> Unit,
)

/**
 * Authentic One UI 9.0 About App screen (measured directly from One UI 9.0 Clock About screen).
 *
 * Layout:
 * - Top bar with Back icon on the left and optional App Info `(i)` button on the right.
 * - Upper-center hero: optional app icon, bold app name, version line, and optional update status
 *   (including One UI's 4-dot rotating loader).
 * - Optional extra content slot in the middle.
 * - Bottom-anchored stack of tonal pill buttons (e.g. Open Source Licenses).
 */
@Composable
fun OneAboutScreen(
    info: OneAboutInfo,
    modifier: Modifier = Modifier,
    updateState: OneAboutUpdateState = OneAboutUpdateState.Hidden,
    actions: List<OneAboutAction> = emptyList(),
    onNavigateBack: (() -> Unit)? = null,
    onAppInfoClick: (() -> Unit)? = null,
    appInfoContentDescription: String = "App info",
    navigateBackContentDescription: String = "Navigate up",
    appIcon: (@Composable () -> Unit)? = null,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusTop, bottom = navBottom),
        ) {
            // Top bar: Back + optional App Info (i)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.collapsedTopBarHeight)
                    .padding(horizontal = dimens.floatingToolbarHorizontalMargin),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (onNavigateBack != null) {
                    OneFloatingIconButton(
                        onClick = onNavigateBack,
                        floating = false,
                        contentColor = colors.headerTitle,
                    ) {
                        Icon(
                            imageVector = OneIcons.Back,
                            contentDescription = navigateBackContentDescription,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(dimens.floatingToolbarButtonSize))
                }

                if (onAppInfoClick != null) {
                    OneFloatingIconButton(
                        onClick = onAppInfoClick,
                        floating = false,
                        contentColor = colors.headerTitle,
                    ) {
                        Icon(
                            imageVector = OneIcons.Info,
                            contentDescription = appInfoContentDescription,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(dimens.floatingToolbarButtonSize))
                }
            }

            // Body: Hero on upper section, bottom tonal buttons anchored below
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(64.dp))

                if (appIcon != null) {
                    appIcon()
                    Spacer(modifier = Modifier.height(18.dp))
                }

                Text(
                    text = info.appName,
                    style = typography.aboutTitle,
                    color = colors.headerTitle,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = info.versionText,
                    style = typography.body,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )

                if (!info.subtitle.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = info.subtitle,
                        style = typography.itemSummary,
                        color = colors.textTertiary,
                        textAlign = TextAlign.Center,
                    )
                }

                // Update state area
                when (updateState) {
                    OneAboutUpdateState.Hidden -> Unit
                    is OneAboutUpdateState.Checking -> {
                        Spacer(modifier = Modifier.height(18.dp))
                        OneDotProgressIndicator(size = 38.dp)
                        if (!updateState.message.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = updateState.message,
                                style = typography.body,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    is OneAboutUpdateState.UpToDate -> {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = updateState.message,
                            style = typography.body,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    is OneAboutUpdateState.UpdateAvailable -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = updateState.message,
                            style = typography.body,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        OnePrimaryButton(
                            text = updateState.actionLabel,
                            onClick = updateState.onUpdateClick,
                        )
                    }

                    is OneAboutUpdateState.Error -> {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = updateState.message,
                            style = typography.body,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        if (!updateState.retryLabel.isNullOrEmpty() && updateState.onRetryClick != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            OneTonalButton(
                                text = updateState.retryLabel,
                                onClick = updateState.onRetryClick,
                            )
                        }
                    }
                }

                if (extraContent != null) {
                    Spacer(modifier = Modifier.height(28.dp))
                    Column(
                        modifier = Modifier
                            .widthIn(max = dimens.maxContentWidth)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        content = extraContent,
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // Bottom tonal pill buttons (matching "オープンソースライセンス")
            if (actions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    actions.forEach { action ->
                        OneTonalButton(
                            text = action.label,
                            onClick = action.onClick,
                            modifier = Modifier.widthIn(min = 216.dp),
                        )
                    }
                }
            }
        }
    }
}
