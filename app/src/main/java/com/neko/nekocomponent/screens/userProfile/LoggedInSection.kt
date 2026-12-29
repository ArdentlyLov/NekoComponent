package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import ui.feice.mochi.material3.MochiMaterialTheme

@Composable
fun LoggedInSection(
    modifier: Modifier = Modifier,
    userProfileInfo: UserProfile,
    collectionCovers: List<String> = emptyList(),
    collectionSongCount: Int? = null,
    onCollectionClick: (() -> Unit)? = null,
    listeningSummary: ListeningSummary? = null,
    onSongClick: ((Song) -> Unit)? = null,
    onArtistClick: ((ListeningArtist) -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null,
    isLoggingOut: Boolean = false,
) {
    val spacing = NekoDesign.spacing

    MochiMaterialTheme(useMochiControls = true) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.large),
        ) {
            UserProfileHeader(
                userProfileInfo = userProfileInfo
            )
            NekoSectionCard(title = stringResource(R.string.profile_listening_summary)) {
                CollectionCard(
                    covers = collectionCovers,
                    songCount = collectionSongCount,
                    onClick = onCollectionClick,
                )
            }
            ListeningCalendarCard(summary = listeningSummary)
            ListeningSongsCard(
                title = stringResource(R.string.profile_repeated_songs),
                songs = listeningSummary?.repeatedSongs,
                onSongClick = onSongClick,
            )
            ListeningSongsCard(
                title = stringResource(R.string.profile_other_songs),
                songs = listeningSummary?.otherSongs,
                onSongClick = onSongClick,
            )
            ListeningArtistsCard(
                artists = listeningSummary?.artists,
                onArtistClick = onArtistClick,
            )
            ProfileLogoutButton(onLogoutClick = onLogoutClick, isLoggingOut = isLoggingOut)
        }
    }
}

@PreviewLightDark
@Preview(name = "完整听歌总结", widthDp = 390, heightDp = 2300, locale = "zh", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoggedInSectionPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            LoggedInSection(
                modifier = Modifier,
                userProfileInfo = UserProfile(
                    id = "13456789",
                    source = MusicSourceId.NETEASE,
                    nickname = "Miskia",
                    bio = "我将溺死在你的心中",
                ),
                collectionSongCount = 367,
                onCollectionClick = {},
                listeningSummary = previewListeningSummary(),
                onLogoutClick = {},
            )
        }
    }
}
