package com.neko.nekocomponent.screens.dailyRecom

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun DailyRecomScreen(
    playlistName: String = "每日推荐",
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
){
    PlaylistScreen(
        playlistName = playlistName,
        playlistDescription = "每天为你精心挑选的歌曲",
        onBackClick = onBackClick,
        onShuffleClick = onShareClick
    )
}

@PreviewLightDark
@Composable
private fun DailyRecomScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            DailyRecomScreen()
        }
    }
}