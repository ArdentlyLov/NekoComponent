package com.neko.nekocomponent.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.neko.nekocomponent.screens.mylikePlaylist.MyLikePlaylistScreen
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

internal enum class LibraryDestination {
    FAVORITE,
    SETTINGS,
    MYLIKEPLAYLIST,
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

            LibraryDestination.MYLIKEPLAYLIST -> MyLikePlaylistScreen(
                onBackClick = onBack,
            )
        }
    }
}
