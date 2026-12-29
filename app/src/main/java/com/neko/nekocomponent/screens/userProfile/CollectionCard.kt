package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun CollectionCard(
    covers: List<String>,
    songCount: Int?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    val preview = remember(covers) {
        covers.asSequence().map(String::trim).filter(String::isNotEmpty).take(20).toList()
    }
    val viewAllLabel = stringResource(R.string.profile_collection_view_all)
    val clickModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClickLabel = viewAllLabel, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .clip(NekoDesign.shapes.medium)
            .background(Color(0xFF20252D))
            .then(clickModifier)
            .semantics(mergeDescendants = true) {},
    ) {
        Column(Modifier.fillMaxSize()) {
            repeat(5) { row ->
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    repeat(4) { column ->
                        val index = row * 4 + column
                        CoverTile(
                            cover = preview.getOrNull(index),
                            index = index,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }

        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.60f),
                    0.4f to Color.Black.copy(alpha = 0.20f),
                    1f to Color.Black.copy(alpha = 0.90f),
                ),
            ),
        )

        Text(
            text = stringResource(R.string.profile_collection_title),
            style = NekoDesign.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.TopStart).padding(spacing.large),
        )

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            modifier = Modifier.align(Alignment.BottomEnd).padding(spacing.large),
        ) {
            Text(
                text = when (songCount) {
                    null -> stringResource(R.string.profile_collection_pending)
                    0 -> stringResource(R.string.profile_collection_empty)
                    else -> stringResource(R.string.profile_collection_count, songCount)
                },
                style = NekoDesign.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.End,
            )
            if (onClick != null) {
                Text(
                    text = "$viewAllLabel ›",
                    style = NekoDesign.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.9f),
                )
            } else if (songCount == null || songCount == 0) {
                Text(
                    text = stringResource(
                        if (songCount == null) R.string.profile_collection_pending_hint
                        else R.string.profile_collection_empty_hint,
                    ),
                    style = NekoDesign.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@Composable
private fun CoverTile(cover: String?, index: Int, modifier: Modifier = Modifier) {
    val color = coverPlaceholderColors[index % coverPlaceholderColors.size]
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(color, color.copy(alpha = 0.35f))),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.18f),
            modifier = Modifier.size(28.dp),
        )
        if (cover != null) {
            AsyncImage(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private val coverPlaceholderColors = listOf(
    Color(0xFF40566C), Color(0xFF656081), Color(0xFF7B6650), Color(0xFF536C62),
    Color(0xFF6C5368), Color(0xFF4A6876), Color(0xFF737059), Color(0xFF3E506B),
)

@PreviewLightDark
@Composable
private fun CollectionCardPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            CollectionCard(covers = emptyList(), songCount = 367, onClick = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyCollectionCardPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            CollectionCard(covers = emptyList(), songCount = 0, onClick = null)
        }
    }
}
