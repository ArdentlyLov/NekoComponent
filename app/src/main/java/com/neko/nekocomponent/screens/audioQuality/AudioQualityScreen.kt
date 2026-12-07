package com.neko.nekocomponent.screens.audioQuality

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoDetailPage
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListOption
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

private enum class AudioQuality(
    @get:StringRes val label: Int,
    @get:StringRes val description: Int,
) {
    STANDARD(R.string.audio_quality_standard, R.string.audio_quality_standard_description),
    HIGH(R.string.audio_quality_high, R.string.audio_quality_high_description),
    LOSSLESS(R.string.audio_quality_lossless, R.string.audio_quality_lossless_description),
}

@Composable
internal fun AudioQualityScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    // These selections belong to this preview, not to playback settings.
    var wifiQuality by remember { mutableStateOf(AudioQuality.HIGH) }
    var mobileQuality by remember { mutableStateOf(AudioQuality.STANDARD) }

    NekoDetailPage(
        title = stringResource(R.string.setting_audio_quality),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.audio_quality_preview_note),
            modifier = Modifier.padding(horizontal = NekoDesign.spacing.cardInset),
            style = NekoDesign.typography.bodySmall,
            color = NekoDesign.colors.onSurfaceVariant,
        )

        AudioQualityOptions(
            title = stringResource(R.string.audio_quality_wifi),
            selectedQuality = wifiQuality,
            onQualitySelected = { wifiQuality = it },
        )

        AudioQualityOptions(
            title = stringResource(R.string.audio_quality_mobile),
            selectedQuality = mobileQuality,
            onQualitySelected = { mobileQuality = it },
        )
    }
}

@Composable
private fun AudioQualityOptions(
    title: String,
    selectedQuality: AudioQuality,
    onQualitySelected: (AudioQuality) -> Unit,
) {
    NekoSectionCard(title = title) {
        Column(modifier = Modifier.selectableGroup()) {
            AudioQuality.entries.forEachIndexed { index, quality ->
                if (index > 0) NekoListDivider(alignEndToChevron = false)
                NekoListOption(
                    title = stringResource(quality.label),
                    subTitle = stringResource(quality.description),
                    selected = selectedQuality == quality,
                    onClick = { onQualitySelected(quality) },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AudioQualityScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            AudioQualityScreen()
        }
    }
}
