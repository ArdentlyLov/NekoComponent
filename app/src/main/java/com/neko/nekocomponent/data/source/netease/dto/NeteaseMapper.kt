package com.neko.nekocomponent.data.source.netease.dto

import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.Playlist
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.data.model.normalizeCoverUrl

fun NeteaseSongDto.toSong(): Song {
    val artist = (artists?.firstOrNull() ?: ar?.firstOrNull())?.name
    val albumDto = album ?: al
    return Song(
        id = id.toString(),
        source = MusicSourceId.NETEASE,
        title = name?.takeIf { it.isNotBlank() } ?: "未知",
        artist = artist?.takeIf { it.isNotBlank() } ?: "未知",
        album = albumDto?.name.orEmpty(),
        durationMs = duration ?: dt ?: 0L,
        coverUrl = normalizeCoverUrl(albumDto?.picUrl),
        isVip = fee == 1 || fee == 4,
    )
}

fun NeteasePlaylistDto.toPlaylist(): Playlist = Playlist(
    id = id.toString(),
    source = MusicSourceId.NETEASE,
    name = name?.takeIf { it.isNotBlank() } ?: "未知歌单",
    coverUrl = normalizeCoverUrl(coverImgUrl),
    creatorName = creator?.nickname.orEmpty(),
    creatorAvatarUrl = normalizeCoverUrl(creator?.avatarUrl),
    trackCount = trackCount,
    playCount = playCount,
    description = description.orEmpty(),
)

fun NeteaseProfileDto.toUserProfile(): UserProfile? {
    if (userId == 0L) return null
    return UserProfile(
        id = userId.toString(),
        source = MusicSourceId.NETEASE,
        nickname = nickname?.takeIf { it.isNotBlank() } ?: "未知",
        avatarUrl = normalizeCoverUrl(avatarUrl),
    )
}
