package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun NekoActionButton(
    onShuffleClick: () -> Unit = {},
    onPlayAll: () -> Unit = {},
    onAddClick: () -> Unit = {},
){
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(NekoDesign.colors.onSurface.copy(alpha = 0.08f))
                .clickable { onShuffleClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "随机播放",
                tint = NekoDesign.colors.onSurface,
            )
        }

        Spacer(Modifier.width(16.dp))

        Button(
            onClick = onPlayAll,
            modifier = Modifier
                .height(56.dp)
                .width(160.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = NekoDesign.colors.onSurface,
                contentColor = NekoDesign.colors.surface,
            ),
            contentPadding = PaddingValues(0.dp),
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(text = stringResource(R.string.nav_playlist_player), fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.width(16.dp))

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(NekoDesign.colors.onSurface.copy(alpha = 0.08f))
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "添加",
                tint = NekoDesign.colors.onSurface,
            )
        }
    }

    Spacer(Modifier.height(10.dp))
}

@PreviewLightDark
@Composable
private fun PlayListScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            NekoActionButton()
        }
    }
}