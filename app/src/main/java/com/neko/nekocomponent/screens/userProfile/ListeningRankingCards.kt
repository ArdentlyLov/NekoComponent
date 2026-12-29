package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.neko.nekocomponent.R
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard

@Composable
internal fun ListeningSongsCard(
    title: String,
    songs: List<ListeningSong>?,
    onSongClick: ((Song) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    NekoCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
            RankingTitle(title)
            if (songs.isNullOrEmpty()) {
                StatisticsPlaceholder(pending = songs == null)
            } else {
                songs.forEachIndexed { index, entry ->
                    val featured = index == 0
                    val onClick = onSongClick?.let { callback -> { callback(entry.song) } }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                            .semantics(mergeDescendants = true) {}
                            .padding(vertical = spacing.extraSmall),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    ) {
                        RankingArtwork(
                            url = entry.song.coverUrl,
                            modifier = Modifier.size(if (featured) 88.dp else 48.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (featured) {
                                Text(
                                    text = stringResource(R.string.profile_play_count, entry.playCount),
                                    style = NekoDesign.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NekoDesign.colors.primary,
                                )
                            }
                            Text(
                                text = entry.song.title,
                                style = if (featured) NekoDesign.typography.titleLarge else NekoDesign.typography.bodyLarge,
                                color = NekoDesign.colors.onSurface,
                                maxLines = if (featured) 2 else 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.song.artist,
                                style = NekoDesign.typography.bodySmall,
                                color = NekoDesign.colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!featured) {
                            Text(
                                text = stringResource(R.string.profile_play_count, entry.playCount),
                                style = NekoDesign.typography.labelMedium,
                                color = NekoDesign.colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ListeningArtistsCard(
    artists: List<ListeningArtist>?,
    onArtistClick: ((ListeningArtist) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    NekoCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
            RankingTitle(stringResource(R.string.profile_frequent_artists))
            if (artists.isNullOrEmpty()) {
                StatisticsPlaceholder(pending = artists == null)
            } else {
                artists.forEachIndexed { index, artist ->
                    val onClick = onArtistClick?.let { callback -> { callback(artist) } }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                            .semantics(mergeDescendants = true) {}
                            .padding(vertical = spacing.extraSmall),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    ) {
                        Text(
                            text = (index + 1).toString().padStart(2, '0'),
                            style = NekoDesign.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NekoDesign.colors.primary,
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = artist.name,
                                style = NekoDesign.typography.titleMedium,
                                color = NekoDesign.colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(R.string.profile_artist_song_count, artist.songCount),
                                style = NekoDesign.typography.bodySmall,
                                color = NekoDesign.colors.onSurfaceVariant,
                            )
                        }
                        RankingArtwork(
                            url = artist.avatarUrl,
                            initial = artist.name.take(1),
                            round = true,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankingTitle(title: String) {
    Text(
        text = title,
        style = NekoDesign.typography.labelLarge,
        color = NekoDesign.colors.onSurfaceVariant,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun StatisticsPlaceholder(pending: Boolean) {
    Text(
        text = stringResource(
            if (pending) R.string.profile_statistics_pending_hint else R.string.profile_statistics_empty,
        ),
        style = NekoDesign.typography.bodyMedium,
        color = NekoDesign.colors.onSurfaceVariant,
        modifier = Modifier.padding(vertical = NekoDesign.spacing.large),
    )
}

@Composable
internal fun RankingArtwork(
    url: String,
    modifier: Modifier = Modifier,
    initial: String? = null,
    round: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(if (round) CircleShape else NekoDesign.shapes.small)
            .background(NekoDesign.colors.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (initial != null) {
            Text(
                text = initial,
                style = NekoDesign.typography.titleLarge,
                color = NekoDesign.colors.onSecondaryContainer,
            )
        } else {
            Icon(
                Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = NekoDesign.colors.onSecondaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp),
            )
        }
        if (url.isNotBlank()) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
