package com.neko.nekocomponent.ui.glass

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Floating navigation for a background recorded with [nekoGlassSource].
 * Supply the outer margins and system insets through [modifier]. Items should be unique
 * stable values. [label] names the tab, so its [icon] should be decorative.
 */
@Composable
fun <T> NekoGlassBottomNav(
    items: List<T>,
    selectedItem: T,
    onSelected: (T) -> Unit,
    backdrop: NekoGlassBackdrop?,
    label: @Composable (T) -> String,
    icon: @Composable (T, Modifier) -> Unit,
    modifier: Modifier = Modifier,
    preset: NekoGlassPreset = NekoGlassPresets.NekoClear,
    darkTheme: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
) {
    if (items.isEmpty()) return
    val selectedIndex = items.indexOf(selectedItem)
    val progress = animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "Neko tab selection",
    )
    val ink = NekoGlassPresets.controlInk(darkTheme)
    val selection = NekoGlassPresets.tabTint(darkTheme)
    val labelStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .nekoGlass(backdrop, preset, darkTheme)
            .padding(4.dp)
            .drawWithCache {
                val step = size.width / items.size
                val inset = minOf(2.dp.toPx(), step / 4f, size.height / 4f)
                val marker = Size(step - 2f * inset, size.height - 2f * inset)
                val radius = CornerRadius(marker.height * 0.5f)
                val rtl = layoutDirection == LayoutDirection.Rtl
                onDrawBehind {
                    if (selectedIndex >= 0) {
                        val index = progress.value.coerceIn(0f, items.lastIndex.toFloat())
                        val column = if (rtl) items.lastIndex - index else index
                        drawRoundRect(selection, Offset(step * column + inset, inset), marker, radius)
                    }
                }
            }
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            key(item) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(CircleShape)
                        .selectable(
                            selected = index == selectedIndex,
                            role = Role.Tab,
                            onClick = { onSelected(item) },
                        )
                        .padding(horizontal = 3.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    CompositionLocalProvider(LocalContentColor provides ink) {
                        icon(item, Modifier.size(26.dp))
                        Text(
                            text = label(item),
                            style = labelStyle,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
