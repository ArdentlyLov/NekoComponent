package com.neko.nekocomponent.data.source.netease

import com.google.gson.Gson
import com.neko.nekocomponent.data.model.AudioQuality
import com.neko.nekocomponent.data.model.Lyrics
import com.neko.nekocomponent.data.model.Playlist
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.data.network.ApiException
import com.neko.nekocomponent.data.source.netease.dto.NeteaseLyricResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteasePlaylistDetailResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseQrCheckResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseQrUnikeyResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseSearchResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseSongDetailResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseSongUrlResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseUserPlaylistsResponse
import com.neko.nekocomponent.data.source.netease.dto.NeteaseUserProfileResponse
import com.neko.nekocomponent.data.source.netease.dto.toPlaylist
import com.neko.nekocomponent.data.source.netease.dto.toSong
import com.neko.nekocomponent.data.source.netease.dto.toUserProfile
import java.net.URLEncoder

class NeteaseApi(
    private val http: NeteaseHttpClient,
    private val auth: NeteaseAuthManager,
) {
    private val gson = Gson()
    private var pendingUnikey: String? = null

    private suspend inline fun <reified T : Any> request(apiPath: String, data: Map<String, Any?>): T {
        val body = http.eapi(apiPath, data)
        val response = gson.fromJson(body, T::class.java)
            ?: throw ApiException(-1, "响应解析失败: $body")
        checkCode(response)
        return response
    }

    private fun checkCode(response: Any) {
        // 二维码轮询用 800/801/802/803 表示状态，不能按普通接口的 200 判断
        if (response is NeteaseQrCheckResponse) return
        val (code, message) = when (response) {
            is NeteaseSearchResponse -> response.code to response.message
            is NeteaseSongDetailResponse -> response.code to response.message
            is NeteaseSongUrlResponse -> response.code to response.message
            is NeteaseLyricResponse -> response.code to response.message
            is NeteasePlaylistDetailResponse -> response.code to response.message
            is NeteaseUserPlaylistsResponse -> response.code to response.message
            is NeteaseUserProfileResponse -> response.code to response.message
            is NeteaseQrUnikeyResponse -> response.code to response.message
            else -> return
        }
        if (code != 200) throw ApiException(code, message ?: "网易云接口返回 code=$code")
    }

    suspend fun searchSongs(query: String, limit: Int): List<Song> {
        val response: NeteaseSearchResponse = request(
            "/api/search/get",
            mapOf("s" to query, "type" to 1, "limit" to limit, "offset" to 0),
        )
        return response.result?.songs.orEmpty().map { it.toSong() }
    }

    suspend fun getSongDetail(ids: List<String>): List<Song> {
        if (ids.isEmpty()) return emptyList()
        val c = ids.joinToString(",", "[", "]") { "{\"id\":${it.toLongOrNull() ?: 0}}" }
        val response: NeteaseSongDetailResponse = request(
            "/api/v3/song/detail",
            mapOf("c" to c),
        )
        return response.songs.orEmpty().map { it.toSong() }
    }

    suspend fun getSongUrl(songId: Long, quality: AudioQuality): String? {
        val response: NeteaseSongUrlResponse = request(
            "/api/song/enhance/player/url",
            mapOf("ids" to "[$songId]", "br" to quality.bitrate()),
        )
        val url = response.data?.firstOrNull()?.url
        return url?.takeIf { it.isNotBlank() && it != "null" }
    }

    suspend fun getLyrics(songId: Long): Lyrics {
        val response: NeteaseLyricResponse = request(
            "/api/song/lyric",
            mapOf("id" to songId, "lv" to -1, "tv" to -1, "kv" to -1),
        )
        return Lyrics(
            original = response.lrc?.lyric.orEmpty(),
            translation = response.tlyric?.lyric.orEmpty(),
            instrumental = response.nolyric || response.pureMusic,
        )
    }

    suspend fun getPlaylistDetail(playlistId: String): Playlist {
        val id = playlistId.toLongOrNull() ?: throw ApiException(-1, "无效歌单 id: $playlistId")
        val response: NeteasePlaylistDetailResponse = request(
            "/api/v6/playlist/detail",
            mapOf("id" to id, "n" to 100000, "s" to 1000),
        )
        return response.playlist?.toPlaylist() ?: throw ApiException(-1, "歌单不存在")
    }

    suspend fun getPlaylistTracks(playlistId: String): List<Song> {
        val id = playlistId.toLongOrNull() ?: throw ApiException(-1, "无效歌单 id: $playlistId")
        val response: NeteasePlaylistDetailResponse = request(
            "/api/v6/playlist/detail",
            mapOf("id" to id, "n" to 100000, "s" to 1000),
        )
        val ids = response.playlist?.trackIds.orEmpty().take(1000).map { it.id.toString() }
        return getSongDetail(ids)
    }

    suspend fun getUserPlaylists(userId: String): List<Playlist> {
        val response: NeteaseUserPlaylistsResponse = request(
            "/api/user/playlist",
            mapOf("uid" to (userId.toLongOrNull() ?: 0L), "limit" to 100, "offset" to 0, "includeVideo" to true),
        )
        return response.playlist.orEmpty().map { it.toPlaylist() }
    }

    suspend fun createQrLogin(): String {
        val response: NeteaseQrUnikeyResponse = request("/api/login/qrcode/unikey", mapOf("type" to 3))
        val unikey = response.unikey?.takeIf { it.isNotBlank() }
            ?: response.data?.unikey?.takeIf { it.isNotBlank() }
            ?: throw ApiException(-1, "获取 unikey 失败")
        pendingUnikey = unikey
        return "https://music.163.com/login?codekey=$unikey"
    }

    suspend fun pollQrLoginResult(): QrLoginState {
        val unikey = pendingUnikey ?: return QrLoginState.Expired
        val response: NeteaseQrCheckResponse = request(
            "/api/login/qrcode/client/login",
            mapOf("key" to unikey, "type" to 3),
        )
        val cookie = response.cookie.orEmpty()
        if (cookie.isNotBlank()) auth.saveBodyCookie(cookie)
        return when (response.code) {
            803, 8821 -> QrLoginState.Success
            802 -> QrLoginState.Scanned
            800 -> QrLoginState.Expired
            else -> QrLoginState.Waiting
        }
    }

    fun clearPendingQrLogin() {
        pendingUnikey = null
    }

    suspend fun fetchUserProfile(): UserProfile? {
        val response: NeteaseUserProfileResponse = request("/api/w/nuser/account/get", emptyMap())
        val profile = response.profile?.toUserProfile() ?: return null
        auth.saveUser(profile)
        return profile
    }

    suspend fun logout() {
        pendingUnikey = null
        auth.clear()
    }

    fun restoreUser(): UserProfile? {
        if (!auth.hasSession()) return null
        return auth.currentUser()
    }

    fun qrLoginQrImageUrl(unikeyLoginUrl: String): String =
        "https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=" +
            URLEncoder.encode(unikeyLoginUrl, "UTF-8")

    fun currentUser(): UserProfile? = auth.currentUser()

    private fun AudioQuality.bitrate(): Int = when (this) {
        AudioQuality.LOW -> 64000
        AudioQuality.STANDARD -> 128000
        AudioQuality.HIGHER -> 192000
        AudioQuality.EXHIGH -> 320000
        AudioQuality.LOSSLESS -> 700000
        AudioQuality.HIRE -> 2000000
    }
}

sealed interface QrLoginState {
    data object Waiting : QrLoginState
    data object Scanned : QrLoginState
    data object Success : QrLoginState
    data object Expired : QrLoginState
}
