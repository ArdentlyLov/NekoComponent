package com.neko.nekocomponent.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.neko.nekocomponent.screens.artists.ArtistsScreen
import com.neko.nekocomponent.screens.dailyRecom.DailyRecomScreen
import com.neko.nekocomponent.screens.mylikePlaylist.MyLikePlaylistScreen
import com.neko.nekocomponent.screens.onlinePlaylist.OnlinePlaylistScreen
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.screens.privateRadar.PrivateRadarScreen
import com.neko.nekocomponent.screens.recentlyPlayed.RecentlyPlayedScreen
import com.neko.nekocomponent.screens.roamingMode.RoamingModeScreen
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

internal enum class LibraryDestination {
    FAVORITE,
    SETTINGS,
    MY_LIKE_PLAYLIST,
    PRIVATE_RADAR,
    DAILY_RECOM,
    RECENTLY_PLAYED,
    FOLLOWED_ARTISTS,
    ONLINE_PLAYLIST,
    ROAMING_MODE,
}

@Composable
internal fun LibraryNavigation(
    mainContent: @Composable (onNavigate: (LibraryDestination) -> Unit) -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf<LibraryDestination?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    val onBack: () -> Unit = { destination = null }

    BackHandler(enabled = destination != null, onBack = onBack)

    SlideOverPageTransition(
        detail = destination,
        preload = LibraryDestination.SETTINGS,
        onSwipeBack = onBack,
        rootContent = {
            stateHolder.SaveableStateProvider("main") {
                mainContent { if (destination == null) destination = it }
            }
        },
    ) { page ->
        when (page) {
            LibraryDestination.SETTINGS -> SettingsNavigation { onNavigate ->
                SettingScreen(onNavigate = onNavigate, onBackClick = onBack)
            }
            LibraryDestination.FAVORITE -> PlaylistScreen(
                onBackClick = onBack,
                onPlayAll = {},
                onTrackClick = {},
            )

            LibraryDestination.MY_LIKE_PLAYLIST -> MyLikePlaylistScreen(
                onBackClick = onBack,
            )

            LibraryDestination.PRIVATE_RADAR -> PrivateRadarScreen(
                onBackClick = onBack,
            )

            LibraryDestination.DAILY_RECOM -> DailyRecomScreen(
                onBackClick = onBack,
            )

            LibraryDestination.RECENTLY_PLAYED -> RecentlyPlayedScreen(
                onBackClick = onBack,
            )

            LibraryDestination.FOLLOWED_ARTISTS -> ArtistsNavigation { onArtistClick ->
                ArtistsScreen(
                    onBackClick = onBack,
                    onArtistClick = onArtistClick,
                )
            }

            LibraryDestination.ONLINE_PLAYLIST -> OnlinePlaylistScreen(
                onBackClick = onBack,
            )

            LibraryDestination.ROAMING_MODE -> RoamingModeScreen(
                onBackClick = onBack,
            )
        }
    }
}
