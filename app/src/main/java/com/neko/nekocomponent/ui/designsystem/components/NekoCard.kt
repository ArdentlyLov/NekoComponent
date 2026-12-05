package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun NekoCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = NekoDesign.spacing
    Card(
        modifier = modifier,
        shape = NekoDesign.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(spacing.cardInset),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            content = content,
        )
    }
}

@PreviewLightDark
@Composable
private fun NekoCardPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface {
            NekoCard{
                Text("card test")
                Text("card test")
                Text("card test")
            }
        }
    }
}