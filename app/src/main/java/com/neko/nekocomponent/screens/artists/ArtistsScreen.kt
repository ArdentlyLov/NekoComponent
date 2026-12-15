package com.neko.nekocomponent.screens.artists

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoItemCard
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoSearchField
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

internal data class FollowedArtist(
    val id: String,
    val name: String,
    val genre: String,
    val songCount: Int,
    val color: Color,
    val verified: Boolean = false,
)

private val mockArtists = listOf(
    FollowedArtist("1", "Haruka Nakamura", "Ambient", 42, Color(0xFF7C8CFF), verified = true),
    FollowedArtist("2", "Neko Waves", "Electronic", 28, Color(0xFF6C5CE7)),
    FollowedArtist("3", "Luna Park", "Dream pop", 23, Color(0xFF00B894)),
    FollowedArtist("4", "Soft Beats", "Lo-fi", 35, Color(0xFFE17055)),
    FollowedArtist("5", "Chill Factory", "Chillout", 19, Color(0xFF0984E3)),
    FollowedArtist("6", "Aimer", "J-pop", 51, Color(0xFFD63031), verified = true),
    FollowedArtist("7", "Yoasobi", "J-pop", 38, Color(0xFFE84393), verified = true),
    FollowedArtist("8", "Kenshi Yonezu", "J-pop", 47, Color(0xFF00CEC9), verified = true),
    FollowedArtist("9", "Fujii Kaze", "City pop", 31, Color(0xFF00A383), verified = true),
    FollowedArtist("10", "Eve", "J-pop", 26, Color(0xFF8E44AD), verified = true),
    FollowedArtist("11", "Yorushika", "Rock", 33, Color(0xFF2D9CDB)),
    FollowedArtist("12", "Milet", "Pop", 21, Color(0xFF2F80ED)),
    FollowedArtist("13", "Zutomayo", "J-rock", 24, Color(0xFFEB5757)),
    FollowedArtist("14", "Vaundy", "Pop", 18, Color(0xFFF2994A)),
    FollowedArtist("15", "RADWIMPS", "Rock", 29, Color(0xFF4F4F4F), verified = true),
    FollowedArtist("16", "Tatsuya Kitani", "Rock", 16, Color(0xFF9B51E0)),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ArtistsScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onArtistClick: (FollowedArtist) -> Unit = {},
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val hazeState = remember { HazeState() }
    val backButtonBackdrop = rememberNekoGlassBackdrop()
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)
    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    var query by remember { mutableStateOf("") }
    val searchHistory = remember { mutableStateListOf<String>() }

    fun recordHistory(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        searchHistory.remove(trimmed)
        searchHistory.add(0, trimmed)
        if (searchHistory.size > 8) searchHistory.removeAt(searchHistory.lastIndex)
    }

    val trimmedQuery = query.trim()
    val filteredArtists = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            mockArtists
        } else {
            mockArtists.filter {
                it.name.contains(trimmedQuery, ignoreCase = true) ||
                    it.genre.contains(trimmedQuery, ignoreCase = true)
            }
        }
    }

    NekoCollapsingTitleLayout(
        listState = listState,
        headerHeight = headerHeight,
        bottomInset = safeDrawing.calculateBottomPadding(),
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .trackOverscrollTouch(overscroll)
            .nestedScroll(overscroll),
    ) { titleProgress, contentPadding, contentHeightModifier ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .background(colors.background)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = contentPadding,
        ) {
            item(key = "artists_content") {
                Column(
                    modifier = contentHeightModifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_library_followed_artists),
                        progress = titleProgress,
                    )

                    NekoSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        onSearch = { recordHistory(query) },
                    )

                    if (trimmedQuery.isEmpty() && searchHistory.isNotEmpty()) {
                        RecentSearches(
                            history = searchHistory,
                            onPick = { term ->
                                query = term
                                recordHistory(term)
                            },
                            onClear = { searchHistory.clear() },
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (trimmedQuery.isEmpty()) {
                                stringResource(R.string.artists_following_count, filteredArtists.size)
                            } else {
                                stringResource(R.string.artists_result_count, filteredArtists.size)
                            },
                            modifier = Modifier
                                .padding(start = spacing.cardInset)
                                .semantics { heading() },
                            style = NekoDesign.typography.titleSmall,
                            color = colors.onSurfaceVariant,
                        )

                        if (filteredArtists.isEmpty()) {
                            ArtistsEmptyState(query = trimmedQuery)
                        } else {
                            filteredArtists.forEach { artist ->
                                ArtistCard(
                                    artist = artist,
                                    onClick = { onArtistClick(artist) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isScrolled) {
            NekoProgressiveHazeTopBar(
                hazeState = hazeState,
                isScrolled = true,
                height = headerHeight,
                showBackground = false,
                hazeStyle = HazeStyle(
                    backgroundColor = colors.background,
                    tint = HazeTint(colors.background.copy(alpha = 0.30f)),
                    blurRadius = 24.dp,
                ),
            )
        }

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_library_followed_artists),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@Composable
private fun ArtistCard(
    artist: FollowedArtist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors
    val spacing = NekoDesign.spacing

    NekoItemCard(
        modifier = modifier
            .clip(NekoDesign.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.cardInset, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            ArtistAvatar(artist)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = artist.name,
                        modifier = Modifier.weight(1f, fill = false),
                        style = NekoDesign.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (artist.verified) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.artists_song_count, artist.genre, artist.songCount),
                    style = NekoDesign.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ArtistAvatar(artist: FollowedArtist) {
    val textColor = if (artist.color.luminance() > 0.55f) Color(0xFF1C1B1F) else Color.White

    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        artist.color,
                        lerp(artist.color, Color.White, 0.32f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = artistInitials(artist.name),
            style = NekoDesign.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
        )
    }
}

private fun artistInitials(name: String): String =
    name.split(' ')
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

@Composable
private fun RecentSearches(
    history: List<String>,
    onPick: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.nav_search_recent),
                style = NekoDesign.typography.labelMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.nav_search_clean),
                style = NekoDesign.typography.labelMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onClear)
                    .padding(horizontal = spacing.small, vertical = 4.dp),
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            history.forEach { term ->
                RecentSearchChip(label = term, onClick = { onPick(term) })
            }
        }
    }
}

@Composable
private fun RecentSearchChip(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = CircleShape,
        color = NekoDesign.colors.surfaceVariant,
        contentColor = NekoDesign.colors.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = NekoDesign.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ArtistsEmptyState(query: String, modifier: Modifier = Modifier) {
    val colors = NekoDesign.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = NekoDesign.spacing.cardInset, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(NekoDesign.spacing.small),
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = stringResource(R.string.artists_empty_title, query),
            style = NekoDesign.typography.titleMedium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.artists_empty_hint),
            style = NekoDesign.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@PreviewLightDark
@Composable
private fun ArtistsPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            ArtistsScreen()
        }
    }
}
