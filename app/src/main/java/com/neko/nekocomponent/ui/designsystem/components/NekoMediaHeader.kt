package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun NekoMediaHeader(
    playlistName: String = "Playlist Name",
    coverColor: Color = Color(0xFFB2A1D1),
    coverImg: Color = Color(0xFFB2A1D1),
    playlistTrackCount: Int = 0
){
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(top = topInset + 68.dp),
        horizontalAlignment = Alignment.CenterHorizontally,)
    {
        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(coverColor),
        ) {
            // first cover img
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = playlistName,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = NekoDesign.colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(
                R.string.nav_playlist_media_header_track_count,
                playlistTrackCount
            ),
            fontSize = 14.sp,
            color = NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.6f),
        )

        Spacer(Modifier.height(32.dp))
    }
}

@PreviewLightDark
@Composable
private fun PlayListScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            NekoMediaHeader()
        }
    }
}