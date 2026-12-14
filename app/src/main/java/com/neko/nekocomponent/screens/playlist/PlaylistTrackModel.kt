package com.neko.nekocomponent.screens.playlist

import androidx.compose.ui.graphics.Color

data class PlaylistTrack(
    val id: String,
    val title: String,
    val artist: String,
    val coverColor: Color = Color.Gray,
    val isStarred: Boolean = true,
)