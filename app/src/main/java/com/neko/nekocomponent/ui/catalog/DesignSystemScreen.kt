package com.neko.nekocomponent.ui.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.LocalFloatingNavClearance
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun DesignSystemScreen(modifier: Modifier = Modifier) {
    val spacing = NekoDesign.spacing
    val motion = NekoDesign.motion
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(spacing.pageInset)
            .padding(bottom = LocalFloatingNavClearance.current),
        verticalArrangement = Arrangement.spacedBy(spacing.large),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            Text(
                text = stringResource(R.string.design_title),
                style = NekoDesign.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.design_intro),
                style = NekoDesign.typography.bodyMedium,
                color = NekoDesign.colors.onSurfaceVariant,
            )
        }

        NekoCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.design_card_title),
                style = NekoDesign.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.design_card_description),
                style = NekoDesign.typography.bodyMedium,
            )
            Column {
                FilledTonalButton(onClick = { expanded = !expanded }) {
                    Text(
                        stringResource(
                            if (expanded) R.string.design_hide_details else R.string.design_show_details,
                        ),
                    )
                }
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(
                        animationSpec = motion.contentEnter(),
                        expandFrom = Alignment.Top,
                    ) + fadeIn(animationSpec = motion.contentEnter()),
                    exit = shrinkVertically(
                        animationSpec = motion.contentExit(),
                        shrinkTowards = Alignment.Top,
                    ) + fadeOut(animationSpec = motion.contentExit()),
                ) {
                    Text(
                        text = stringResource(R.string.design_card_details),
                        modifier = Modifier.padding(top = spacing.small),
                        style = NekoDesign.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DesignSystemScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface {
            DesignSystemScreen()
        }
    }
}
