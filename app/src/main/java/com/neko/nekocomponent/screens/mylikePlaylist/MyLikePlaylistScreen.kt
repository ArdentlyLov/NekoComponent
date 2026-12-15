package com.neko.nekocomponent.screens.mylikePlaylist

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun MyLikePlaylistScreen(
    playlistName: String = "AdazakuraLov 喜欢的音乐",
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
){
    PlaylistScreen(
        playlistName = playlistName,
        onBackClick = onBackClick,
        onShuffleClick = onShareClick
    )
}

@PreviewLightDark
@Composable
private fun MyLikePlaylistScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            MyLikePlaylistScreen()
        }
    }
}