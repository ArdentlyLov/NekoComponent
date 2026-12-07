package com.neko.nekocomponent.screens.lyrics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoDetailPage
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListOption
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
internal fun LyricsScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    var centerLyrics by remember { mutableStateOf(true) }
    val alignment = if (centerLyrics) TextAlign.Center else TextAlign.Start

    NekoDetailPage(
        title = stringResource(R.string.setting_lyrics),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        LyricsPreview(alignment = alignment)

        NekoSectionCard(title = stringResource(R.string.lyrics_alignment)) {
            Column(modifier = Modifier.selectableGroup()) {
                NekoListOption(
                    title = stringResource(R.string.lyrics_align_center),
                    selected = centerLyrics,
                    onClick = { centerLyrics = true },
                )
                NekoListDivider(alignEndToChevron = false)
                NekoListOption(
                    title = stringResource(R.string.lyrics_align_start),
                    selected = !centerLyrics,
                    onClick = { centerLyrics = false },
                )
            }
        }
    }
}

@Composable
private fun LyricsPreview(alignment: TextAlign) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val typography = NekoDesign.typography

    NekoSectionCard(
        title = stringResource(R.string.lyrics_preview),
        contentPadding = PaddingValues(spacing.cardInset),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            Text(
                text = stringResource(R.string.lyrics_preview_previous),
                modifier = Modifier.fillMaxWidth(),
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = alignment,
            )
            Text(
                text = stringResource(R.string.lyrics_preview_current),
                modifier = Modifier.fillMaxWidth(),
                style = typography.titleLarge,
                color = colors.primary,
                textAlign = alignment,
            )
            Text(
                text = stringResource(R.string.lyrics_preview_next),
                modifier = Modifier.fillMaxWidth(),
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = alignment,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LyricsScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            LyricsScreen()
        }
    }
}
