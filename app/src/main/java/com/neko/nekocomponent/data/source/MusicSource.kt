package com.neko.nekocomponent.data.source

import com.neko.nekocomponent.data.model.AudioQuality
import com.neko.nekocomponent.data.model.Lyrics
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.Playlist
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.data.model.UserProfile

interface MusicSource {
    val id: MusicSourceId

    val supportsLogin: Boolean get() = false

    suspend fun search(query: String, limit: Int = 30): List<Song>

    suspend fun getSongUrl(
        song: Song,
        quality: AudioQuality = AudioQuality.STANDARD,
    ): String?

    suspend fun getLyrics(song: Song): Lyrics

    suspend fun getSongDetail(ids: List<String>): List<Song>

    suspend fun getPlaylist(playlistId: String): Playlist

    suspend fun getPlaylistTracks(playlistId: String): List<Song>

    suspend fun getUserPlaylists(userId: String): List<Playlist>

    suspend fun login(): Boolean = false

    suspend fun logout() {}

    suspend fun currentUser(): UserProfile? = null

}