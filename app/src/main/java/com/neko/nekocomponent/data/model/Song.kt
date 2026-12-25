package com.neko.nekocomponent.data.model

data class Song(
    val id: String,
    val source: MusicSourceId,
    val title: String,
    val artist: String,
    val album: String = "",
    val durationMs: Long = 0L,
    val coverUrl: String = "",
    val isVip: Boolean = false,
    val quality: AudioQuality = AudioQuality.STANDARD,
)