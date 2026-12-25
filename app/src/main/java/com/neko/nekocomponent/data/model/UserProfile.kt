package com.neko.nekocomponent.data.model

data class UserProfile(
    val id: String,
    val source: MusicSourceId,
    val nickname: String,
    val avatarUrl: String = "",
)