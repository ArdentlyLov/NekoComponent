package com.neko.nekocomponent.data.model

enum class UserTier{
    Standard,
    Premium,
}

data class UserProfile(
    val id: String = "1234567890",
    val source: MusicSourceId,
    val nickname: String = "Miskia",
    val avatarUrl: String = "",
    val bio: String = "我将溺死在你的心中",
    val tier: UserTier = UserTier.Standard,
)