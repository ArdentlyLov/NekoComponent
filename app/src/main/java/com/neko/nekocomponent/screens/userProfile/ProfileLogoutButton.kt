package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonStyle

@Composable
internal fun ProfileLogoutButton(
    onLogoutClick: (() -> Unit)?,
    isLoggingOut: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors
    MochiButton(
        onClick = { onLogoutClick?.invoke() },
        enabled = onLogoutClick != null && !isLoggingOut,
        style = MochiButtonStyle.Outlined,
        colors = MochiButtonDefaults.colors(MochiButtonStyle.Outlined).copy(
            container = colors.error.copy(alpha = 0.10f),
            content = colors.error,
            outline = colors.error.copy(alpha = 0.35f),
            pressedContainer = colors.error.copy(alpha = 0.16f),
        ),
        minHeight = 48.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(
                if (isLoggingOut) R.string.profile_logging_out else R.string.profile_logout,
            ),
            style = NekoDesign.typography.labelLarge,
            color = if (onLogoutClick != null && !isLoggingOut) colors.error else colors.onSurfaceVariant,
        )
    }
}
