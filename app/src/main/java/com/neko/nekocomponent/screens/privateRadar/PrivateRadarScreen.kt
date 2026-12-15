package com.neko.nekocomponent.screens.privateRadar

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun PrivateRadarScreen(
    playlistName: String = "私人雷达",
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
){
    PlaylistScreen(
        playlistName = playlistName,
        playlistDescription = "根据你的音乐口味生成的私人推荐",
        onBackClick = onBackClick,
        onShuffleClick = onShareClick
    )
}

@PreviewLightDark
@Composable
private fun PrivateRadarScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            PrivateRadarScreen()
        }
    }
}