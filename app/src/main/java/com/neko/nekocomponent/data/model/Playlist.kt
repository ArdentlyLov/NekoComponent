package com.neko.nekocomponent.data.model

data class Playlist(
    val id: String,
    val source: MusicSourceId,
    val name: String,
    val coverUrl: String = "",
    val creatorName: String = "",
    val creatorAvatarUrl: String = "",
    val trackCount: Int = 0,
    val playCount: Long = 0L,
    val description: String = "",
    val songs: List<Song> = emptyList(),
)