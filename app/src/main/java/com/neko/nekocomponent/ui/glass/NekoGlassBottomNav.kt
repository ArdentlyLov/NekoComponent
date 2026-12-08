package com.neko.nekocomponent.ui.glass

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Floating glass navigation. Draw this after (not inside) the page that records [backdrop].
 * The parent supplies placement, margins and window insets. Items should be unique stable values.
 * Select a named [preset] instead of supplying per-component blur and refraction settings.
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
    preset: NekoGlassPreset = NekoGlassPresets.SonifyClear,
    darkTheme: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
) {
    if (items.isEmpty()) return
    val material = rememberNekoGlassMaterial(backdrop, preset, darkTheme)
    val refracts = material.refracts

    val selectedIndex = items.indexOf(selectedItem)
    val indicatorIndex = animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "Neko navigation indicator",
    )
    val selectionInteraction = remember(selectedItem) { MutableInteractionSource() }
    val pressed by selectionInteraction.collectIsPressedAsState()
    val press = animateFloatAsState(
        targetValue = if (refracts && pressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 130 else 170),
        label = "Neko navigation glass press",
    )
    val ink = if (darkTheme) Color.White else Color.Black
    val frostedSelectedInk = MaterialTheme.colorScheme.primary
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        fontSize = 12.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Medium,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(material.surface)
            .padding(4.dp),
    ) {
        if (selectedIndex >= 0) {
            // This decorative sibling matches the row's measured height, including larger text.
            BoxWithConstraints(Modifier.matchParentSize()) {
                val cellWidth = maxWidth / items.size
                SelectionCapsule(
                    material = material,
                    restingWash = ink.copy(alpha = 0.10f),
                    press = press,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset {
                            IntOffset(
                                (cellWidth.toPx() * indicatorIndex.value)
                                    .roundToInt()
                                    .coerceIn(0, (maxWidth - cellWidth).roundToPx()),
                                0,
                            )
                        }
                        .width(cellWidth)
                        .fillMaxHeight(),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                key(item) {
                    val selected = item == selectedItem
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(NekoGlassShape)
                            .selectable(
                                selected = selected,
                                interactionSource = if (selected) selectionInteraction else null,
                                indication = if (selected && refracts) null else LocalIndication.current,
                                role = Role.Tab,
                                onClick = { onSelected(item) },
                            )
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides (if (!refracts && selected) frostedSelectedInk else ink),
                        ) {
                            icon(item, Modifier.size(28.dp))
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
}

@Composable
private fun SelectionCapsule(
    material: NekoGlassMaterial,
    restingWash: Color,
    press: State<Float>,
    modifier: Modifier = Modifier,
) {
    val pressing by remember(press) { derivedStateOf { press.value > 0.001f } }
    Box(
        modifier
            .clip(NekoGlassShape)
            .drawBehind {
                drawRect(restingWash.copy(alpha = restingWash.alpha * (1f - press.value)))
            },
    ) {
        // The second sample is only allocated while there is a visible press animation.
        if (material.refracts && pressing) {
            Box(Modifier.matchParentSize().then(material.selectionPress(press)))
        }
    }
}
