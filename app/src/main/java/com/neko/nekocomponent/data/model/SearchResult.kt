package com.neko.nekocomponent.data.model

data class SearchResult(
    val songs: List<Song>,
    val total: Int = songs.size,
)