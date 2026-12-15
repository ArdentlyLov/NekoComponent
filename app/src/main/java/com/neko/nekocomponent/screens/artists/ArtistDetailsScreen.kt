package com.neko.nekocomponent.screens.artists

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.screens.playlist.PlaylistTrack
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoTrackRow
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

private data class MockAlbum(
    val title: String,
    val year: String,
    val color: Color,
)

private val mockArtistTracks = listOf(
    "Untitled World",
    "Amore",
    "Runaway",
    "Alive",
    "Blue Hour",
    "Tidal Memory",
)

private fun albumsFor(artist: FollowedArtist) = listOf(
    MockAlbum("Blue Hour", "2026", artist.color),
    MockAlbum("Paper Lanterns", "2024", lerp(artist.color, Color(0xFFE17055), 0.45f)),
    MockAlbum("Night Bus", "2023", lerp(artist.color, Color(0xFF425C7A), 0.50f)),
    MockAlbum("Tidal Memory", "2021", lerp(artist.color, Color(0xFF00B894), 0.40f)),
    MockAlbum("After the Rain", "2019", lerp(artist.color, Color(0xFF8E44AD), 0.45f)),
)

@Composable
internal fun ArtistsDetailsScreen(
    artist: FollowedArtist = mockArtists.first(),
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onPlayAll: () -> Unit = {},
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

    val tracks = remember(artist.id) {
        mockArtistTracks.mapIndexed { index, title ->
            PlaylistTrack(
                id = "${artist.id}-$index",
                title = title,
                artist = artist.name,
                coverColor = lerp(
                    artist.color,
                    when (index % 3) {
                        0 -> Color.Black
                        1 -> Color.White
                        else -> Color(0xFF425C7A)
                    },
                    if (index % 3 == 1) 0.35f else 0.22f,
                ),
            )
        }
    }
    val popularTracks = remember(tracks) { tracks.take(4) }
    val albums = remember(artist.id) { albumsFor(artist) }
    val albumCount = remember(artist.songCount) { (artist.songCount / 2).coerceAtLeast(1) }

    NekoCollapsingTitleLayout(
        listState = listState,
        headerHeight = headerHeight,
        bottomInset = safeDrawing.calculateBottomPadding(),
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .trackOverscrollTouch(overscroll)
            .nestedScroll(overscroll),
    ) { titleProgress, contentPadding, _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .background(colors.background)
                .hazeSource(hazeState)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = PaddingValues(
                bottom = contentPadding.calculateBottomPadding(),
            ),
        ) {
            item(key = "artist_hero") {
                ArtistHero(
                    artist = artist,
                    onPlayAll = onPlayAll,
                )
            }

            item(key = "artist_stats") {
                Text(
                    text = stringResource(
                        R.string.artist_details_stats,
                        artist.songCount,
                        albumCount,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = spacing.large)
                        .padding(horizontal = spacing.pageInset),
                    style = NekoDesign.typography.bodyMedium,
                    color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }

            item(key = "artist_latest") {
                LatestReleaseCard(
                    artist = artist,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.pageInset)
                        .padding(bottom = spacing.large),
                )
            }

            item(key = "artist_popular_header") {
                SectionHeader(title = R.string.artist_details_popular)
            }

            itemsIndexed(
                items = popularTracks,
                key = { _, track -> track.id },
            ) { index, track ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    NekoTrackRow(
                        track = track,
                        onClick = {},
                        onMoreClick = {},
                        backdrop = backButtonBackdrop,
                    )
                    if (index != popularTracks.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 88.dp, end = 20.dp),
                            color = colors.onSurfaceVariant.copy(alpha = 0.08f),
                        )
                    }
                }
            }

            item(key = "artist_albums_header") {
                SectionHeader(
                    title = R.string.artist_details_albums,
                    modifier = Modifier.padding(top = spacing.large),
                )
            }

            item(key = "artist_albums") {
                AlbumRow(
                    albums = albums,
                    modifier = Modifier.padding(bottom = spacing.large),
                )
            }

            item(key = "artist_all_header") {
                SectionHeader(title = R.string.artist_details_all_songs)
            }

            itemsIndexed(
                items = tracks,
                key = { _, track -> "all-${track.id}" },
            ) { index, track ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    NekoTrackRow(
                        track = track,
                        onClick = {},
                        onMoreClick = {},
                        backdrop = backButtonBackdrop,
                    )
                    if (index != tracks.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 88.dp, end = 20.dp),
                            color = colors.onSurfaceVariant.copy(alpha = 0.08f),
                        )
                    }
                }
            }

            item(key = "artist_bottom_space") {
                Spacer(Modifier.height(spacing.large))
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
            text = artist.name,
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            trailingIcon = Icons.Filled.Share,
            trailingContentDescription = stringResource(R.string.artist_details_share),
            onTrailingClick = onShareClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@Composable
private fun ArtistHero(
    artist: FollowedArtist,
    onPlayAll: () -> Unit,
) {
    val colors = NekoDesign.colors
    var favorited by remember(artist.id) { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp),
    ) {
        HeroArtwork(
            artist = artist,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.20f),
                        0.35f to Color.Transparent,
                        0.65f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.45f),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to colors.background,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = NekoDesign.spacing.pageInset)
                .padding(bottom = 68.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = artist.name,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (artist.verified) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                HeroCircleButton(
                    size = 52.dp,
                    containerColor = Color.White.copy(alpha = 0.22f),
                    onClick = {},
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = stringResource(R.string.artist_details_info),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1C1C1E))
                        .clickable(role = Role.Button, onClick = onPlayAll),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.artist_details_play),
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }

                HeroCircleButton(
                    size = 52.dp,
                    containerColor = Color.White.copy(alpha = 0.22f),
                    onClick = { favorited = !favorited },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = stringResource(R.string.artist_details_favorite),
                        tint = if (favorited) Color(0xFFFF5A4E) else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCircleButton(
    size: Dp,
    containerColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun HeroArtwork(
    artist: FollowedArtist,
    modifier: Modifier = Modifier,
) {
    val initials = artistInitials(artist.name)

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val base = artist.color

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        lerp(base, Color.White, 0.30f),
                        base,
                        lerp(base, Color.Black, 0.55f),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(width, height),
                ),
            )

            val topGlowCenter = Offset(width * 0.76f, height * 0.24f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.Transparent,
                    ),
                    center = topGlowCenter,
                    radius = width * 0.62f,
                ),
                radius = width * 0.62f,
                center = topGlowCenter,
            )

            val sideGlowCenter = Offset(width * 0.10f, height * 0.52f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(base, Color(0xFF00B894), 0.45f).copy(alpha = 0.35f),
                        Color.Transparent,
                    ),
                    center = sideGlowCenter,
                    radius = width * 0.55f,
                ),
                radius = width * 0.55f,
                center = sideGlowCenter,
            )

            val ringsCenter = Offset(width * 0.82f, height * 0.34f)
            listOf(0.20f, 0.29f, 0.38f, 0.47f).forEach { fraction ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = width * fraction,
                    center = ringsCenter,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }

        Text(
            text = initials,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 92.dp),
            fontSize = 150.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.18f),
        )
    }
}

@Composable
private fun LatestReleaseCard(
    artist: FollowedArtist,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors
    val spacing = NekoDesign.spacing

    Surface(
        modifier = modifier.clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceVariant.copy(alpha = 0.55f),
        contentColor = colors.onSurface,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AlbumCover(
                color = artist.color,
                size = 84.dp,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.artist_details_latest_release),
                    style = NekoDesign.typography.labelMedium,
                    color = colors.onSurfaceVariant.copy(alpha = 0.75f),
                )
                Text(
                    text = stringResource(R.string.artist_details_latest_date),
                    style = NekoDesign.typography.labelSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.55f),
                )
                Text(
                    text = stringResource(R.string.artist_details_latest_title, mockArtistTracks.first()),
                    style = NekoDesign.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.artist_details_single_count, 1),
                    style = NekoDesign.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.65f),
                )
            }
        }
    }
}

@Composable
private fun AlbumCover(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        lerp(color, Color.White, 0.30f),
                        color,
                        lerp(color, Color.Black, 0.45f),
                    ),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = this.size.width
            val height = this.size.height
            val center = Offset(width * 0.72f, height * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.40f), Color.Transparent),
                    center = center,
                    radius = width * 0.55f,
                ),
                radius = width * 0.55f,
                center = center,
            )
            listOf(0.22f, 0.34f, 0.46f).forEach { fraction ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = width * fraction,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }
    }
}

@Composable
private fun AlbumRow(
    albums: List<MockAlbum>,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors
    val spacing = NekoDesign.spacing

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = spacing.pageInset),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(
            items = albums,
            key = { it.title },
        ) { album ->
            Column(
                modifier = Modifier
                    .width(148.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = {}),
            ) {
                AlbumCover(
                    color = album.color,
                    size = 148.dp,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = album.title,
                    style = NekoDesign.typography.bodyLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = album.year,
                    style = NekoDesign.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.65f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors
    val spacing = NekoDesign.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.pageInset)
            .padding(vertical = spacing.small)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(title),
            style = NekoDesign.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
        )
        Spacer(Modifier.width(2.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(26.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun ArtistsDetailsScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            ArtistsDetailsScreen()
        }
    }
}
