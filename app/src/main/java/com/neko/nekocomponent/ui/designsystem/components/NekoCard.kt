package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun NekoCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(NekoDesign.spacing.cardInset),
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = NekoDesign.spacing
    Card(
        modifier = modifier,
        shape = NekoDesign.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            content = content,
        )
    }
}

@Composable
fun NekoItemCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(NekoDesign.spacing.cardInset),
    content: @Composable ColumnScope.() -> Unit,
) {
    // no padding
    val spacing = NekoDesign.spacing
    Card(
        modifier = modifier,
        shape = NekoDesign.shapes.medium,
    ) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            content = content,
        )
    }
}

@Composable
fun NekoSectionCard(
    title: String,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = NekoDesign.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.smallTitleToCard)) {
        Text(
            text = title,
            modifier = Modifier.padding(start = spacing.cardInset).semantics { heading() },
            style = NekoDesign.typography.titleSmall,
            color = NekoDesign.colors.onSurfaceVariant,
        )
        NekoCard(modifier = Modifier.fillMaxWidth(), contentPadding = contentPadding) {
            Column(content = content)
        }
    }
}

@PreviewLightDark
@Composable
private fun NekoCardPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface {
            NekoItemCard{
                Text("card test")
                Text("card test")
                Text("card test")
            }
        }
    }
}