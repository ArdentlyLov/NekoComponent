package com.neko.nekocomponent.screens.userProfile

import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.Song
import java.time.LocalDate

internal fun previewListeningSummary(today: LocalDate = LocalDate.now()): ListeningSummary {
    fun track(id: String, title: String, artist: String, plays: Int) = ListeningSong(
        song = Song(id = id, source = MusicSourceId.NETEASE, title = title, artist = artist),
        playCount = plays,
    )
    return ListeningSummary(
        days = (0L..90L).map { offset ->
            val hours = (0..23).map { hour ->
                if (hour in 18..21) ((offset + hour) % 12 + 2).toInt() else 0
            }
            ListeningDay(today.minusDays(offset), hours.sum(), hours)
        },
        repeatedSongs = listOf(
            track("preview-1", "Keep A Place For Me", "idealism", 466),
            track("preview-2", "WMD-no one (cherry-pie remix)", "cherry-pie", 415),
            track("preview-3", "last time", "idealism", 411),
        ),
        otherSongs = listOf(
            track("preview-4", "a moment of silence", "idealism", 404),
            track("preview-5", "another perspective", "idealism", 395),
            track("preview-6", "Never Know", "jinsang", 296),
            track("preview-7", "combination lock & Apo…", "Apoqu", 281),
            track("preview-8", "Everything about you", "kinissue / No Spirit", 277),
            track("preview-9", "生命線", "ReoNa", 273),
        ),
        artists = listOf(
            ListeningArtist("preview-artist-1", "The Chainsmokers", 11),
            ListeningArtist("preview-artist-2", "R7CKY", 8),
            ListeningArtist("preview-artist-3", "idealism", 7),
        ),
    )
}
