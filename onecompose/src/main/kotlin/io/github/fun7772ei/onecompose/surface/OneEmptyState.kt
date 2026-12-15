package io.github.fun7772ei.onecompose.surface

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * One UI 9 calm Empty State layout (measured from Calendar, Interpreter, and empty lists).
 *
 * Works both centered in an empty screen and embedded inside a [OneCard].
 */
@Composable
fun OneEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    iconContent: (@Composable () -> Unit)? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (iconContent != null) {
            CompositionLocalProvider(LocalContentColor provides colors.iconSecondary) {
                iconContent()
            }
            Spacer(modifier = Modifier.height(14.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.iconSecondary.copy(alpha = 0.72f),
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (!title.isNullOrEmpty()) {
            Text(
                text = title,
                style = typography.dialogTitle,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Text(
            text = message,
            style = typography.body,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )

        if (!actionLabel.isNullOrEmpty() && onActionClick != null) {
            Spacer(modifier = Modifier.height(18.dp))
            OneTonalButton(
                text = actionLabel,
                onClick = onActionClick,
                small = true,
            )
        }
    }
}
