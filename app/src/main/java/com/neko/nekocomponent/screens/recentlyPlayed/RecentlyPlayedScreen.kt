package com.neko.nekocomponent.screens.recentlyPlayed

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun RecentlyPlayedScreen(
    playlistName: String = "最近播放",
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
){
    PlaylistScreen(
        playlistName = playlistName,
        playlistDescription = "最近听过的歌都在这里",
        onBackClick = onBackClick,
        onShuffleClick = onShareClick
    )
}

@PreviewLightDark
@Composable
private fun RecentlyPlayedPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            RecentlyPlayedScreen()
        }
    }
}