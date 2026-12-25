package com.neko.nekocomponent.data.source.netease.dto

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class NeteaseArtistDto(
    @SerializedName("name") val name: String? = null,
)

data class NeteaseAlbumDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("picUrl") val picUrl: String? = null,
)

data class NeteaseSongDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("fee") val fee: Int = 0,
    @SerializedName("duration") val duration: Long? = null,
    @SerializedName("dt") val dt: Long? = null,
    @SerializedName("artists") val artists: List<NeteaseArtistDto>? = null,
    @SerializedName("ar") val ar: List<NeteaseArtistDto>? = null,
    @SerializedName("album") val album: NeteaseAlbumDto? = null,
    @SerializedName("al") val al: NeteaseAlbumDto? = null,
)

data class NeteaseSearchResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("result") val result: NeteaseSearchResultDto? = null,
)

data class NeteaseSearchResultDto(
    @SerializedName("songs") val songs: List<NeteaseSongDto>? = null,
    @SerializedName("songCount") val songCount: Int = 0,
)

data class NeteaseSongDetailResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("songs") val songs: List<NeteaseSongDto>? = null,
)

data class NeteaseSongUrlResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<NeteaseSongUrlItemDto>? = null,
)

data class NeteaseSongUrlItemDto(
    @SerializedName("url") val url: String? = null,
    @SerializedName("freeTrialInfo") val freeTrialInfo: JsonObject? = null,
)

data class NeteaseLyricResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("lrc") val lrc: NeteaseLyricTextDto? = null,
    @SerializedName("tlyric") val tlyric: NeteaseLyricTextDto? = null,
    @SerializedName("nolyric") val nolyric: Boolean = false,
    @SerializedName("pureMusic") val pureMusic: Boolean = false,
)

data class NeteaseLyricTextDto(
    @SerializedName("lyric") val lyric: String? = null,
)

data class NeteasePlaylistDetailResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("playlist") val playlist: NeteasePlaylistDto? = null,
)

data class NeteasePlaylistDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("coverImgUrl") val coverImgUrl: String? = null,
    @SerializedName("trackCount") val trackCount: Int = 0,
    @SerializedName("playCount") val playCount: Long = 0L,
    @SerializedName("description") val description: String? = null,
    @SerializedName("creator") val creator: NeteaseCreatorDto? = null,
    @SerializedName("trackIds") val trackIds: List<NeteaseTrackIdDto>? = null,
)

data class NeteaseCreatorDto(
    @SerializedName("nickname") val nickname: String? = null,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
)

data class NeteaseTrackIdDto(
    @SerializedName("id") val id: Long = 0,
)

data class NeteaseUserPlaylistsResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("playlist") val playlist: List<NeteasePlaylistDto>? = null,
)

data class NeteaseUserProfileResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("profile") val profile: NeteaseProfileDto? = null,
)

data class NeteaseProfileDto(
    @SerializedName("userId") val userId: Long = 0,
    @SerializedName("nickname") val nickname: String? = null,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
)

data class NeteaseQrUnikeyResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("unikey") val unikey: String? = null,
    @SerializedName("data") val data: NeteaseQrUnikeyDataDto? = null,
)

data class NeteaseQrUnikeyDataDto(
    @SerializedName("unikey") val unikey: String? = null,
)

data class NeteaseQrCheckResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String? = null,
    @SerializedName("cookie") val cookie: String? = null,
)
