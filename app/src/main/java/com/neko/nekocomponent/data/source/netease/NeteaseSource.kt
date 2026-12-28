package com.neko.nekocomponent.data.source.netease

import android.content.Context
import com.neko.nekocomponent.data.model.AudioQuality
import com.neko.nekocomponent.data.model.Lyrics
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.Playlist
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.data.source.MusicSource

class NeteaseSource(
    private val api: NeteaseApi,
) : MusicSource {
    override val id = MusicSourceId.NETEASE
    override val supportsLogin = true

    override suspend fun search(query: String, limit: Int): List<Song> =
        api.searchSongs(query, limit)

    override suspend fun getSongUrl(song: Song, quality: AudioQuality): String? {
        require(song.source == id) { "Song 来源不是网易云" }
        val songId = song.id.toLongOrNull() ?: return null
        return api.getSongUrl(songId, quality)
    }

    override suspend fun getLyrics(song: Song): Lyrics {
        require(song.source == id) { "Song 来源不是网易云" }
        val songId = song.id.toLongOrNull() ?: return Lyrics()
        return api.getLyrics(songId)
    }

    override suspend fun getSongDetail(ids: List<String>): List<Song> = api.getSongDetail(ids)

    override suspend fun getPlaylist(playlistId: String): Playlist =
        api.getPlaylistDetail(playlistId)

    override suspend fun getPlaylistTracks(playlistId: String): List<Song> =
        api.getPlaylistTracks(playlistId)

    override suspend fun getUserPlaylists(userId: String): List<Playlist> =
        api.getUserPlaylists(userId)

    override suspend fun login(): Boolean {
        return api.restoreUser() != null
    }

    override suspend fun logout() {
        api.logout()
    }

    override suspend fun currentUser(): UserProfile? = api.currentUser()

    suspend fun createQrLogin(): String = api.createQrLogin()

    suspend fun pollQrLogin(): QrLoginState = api.pollQrLoginResult()

    fun qrImageUrl(loginUrl: String): String = api.qrLoginQrImageUrl(loginUrl)

    fun clearPendingQrLogin() {
        api.clearPendingQrLogin()
    }

    suspend fun fetchUserProfile(): UserProfile? = api.fetchUserProfile()

    fun restoreUser(): UserProfile? = api.restoreUser()

    companion object {
        fun create(context: Context): NeteaseSource {
            val authManager = NeteaseAuthManager(context)
            val httpClient = NeteaseHttpClient(authManager)
            return NeteaseSource(NeteaseApi(httpClient, authManager))
        }
    }
}
