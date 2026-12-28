package com.neko.nekocomponent.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.neko.nekocomponent.screens.playlist.PlaylistScreen
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.screens.userProfile.UserProfileScreen
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

internal enum class HomeDestination {
    PLAYLIST,
    SETTINGS,
    USERPROFILE,
}

@Composable
internal fun HomeNavigation(
    mainContent: @Composable (onNavigate: (HomeDestination) -> Unit) -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf<HomeDestination?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    val onBack: () -> Unit = { destination = null }

    BackHandler(enabled = destination != null, onBack = onBack)

    SlideOverPageTransition(
        detail = destination,
        preload = HomeDestination.SETTINGS,
        onSwipeBack = onBack,
        rootContent = {
            stateHolder.SaveableStateProvider("main") {
                mainContent { if (destination == null) destination = it }
            }
        },
    ) { page ->
        when (page) {
            HomeDestination.SETTINGS -> SettingsNavigation { onNavigate ->
                SettingScreen(onNavigate = onNavigate, onBackClick = onBack)
            }
            HomeDestination.PLAYLIST -> PlaylistScreen(
                onBackClick = onBack,
                onPlayAll = {},
                onTrackClick = {},
            )
            HomeDestination.USERPROFILE -> UserProfileScreen(
                onBackClick = onBack,
                onCancelQrClick = onBack,
            )
        }
    }
}
