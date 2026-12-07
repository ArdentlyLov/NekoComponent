package com.neko.nekocomponent.screens.userInterface

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoDetailPage
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListOption
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

private enum class PreviewTheme(@get:StringRes val label: Int) {
    SYSTEM(R.string.user_interface_theme_system),
    LIGHT(R.string.user_interface_theme_light),
    DARK(R.string.user_interface_theme_dark),
}

@Composable
internal fun UserInterfaceScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    var theme by remember { mutableStateOf(PreviewTheme.SYSTEM) }
    val previewDark = when (theme) {
        PreviewTheme.SYSTEM -> isSystemInDarkTheme()
        PreviewTheme.LIGHT -> false
        PreviewTheme.DARK -> true
    }

    NekoDetailPage(
        title = stringResource(R.string.setting_interface),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        NekoSectionCard(
            title = stringResource(R.string.user_interface_preview),
            contentPadding = PaddingValues(NekoDesign.spacing.cardInset),
        ) {
            // Scope the selected theme to the sample card; leave the rest of the app unchanged.
            NekoComponentTheme(darkTheme = previewDark, dynamicColor = false) {
                InterfacePreviewCard()
            }
        }

        NekoSectionCard(title = stringResource(R.string.user_interface_theme)) {
            Column(modifier = Modifier.selectableGroup()) {
                PreviewTheme.entries.forEachIndexed { index, option ->
                    if (index > 0) NekoListDivider(alignEndToChevron = false)
                    NekoListOption(
                        title = stringResource(option.label),
                        selected = theme == option,
                        onClick = { theme = option },
                    )
                }
            }
        }
    }
}

@Composable
private fun InterfacePreviewCard() {
    val colors = NekoDesign.colors
    val spacing = NekoDesign.spacing
    val typography = NekoDesign.typography
    val shape = NekoDesign.shapes.medium

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.background,
    ) {
        Row(
            modifier = Modifier.padding(spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = shape,
                color = colors.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                Text(
                    text = stringResource(R.string.user_interface_sample_label),
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.user_interface_sample_song),
                    style = typography.titleMedium,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UserInterfaceScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            UserInterfaceScreen()
        }
    }
}
