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
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

internal enum class SearchDestination {
    SETTINGS,
}

@Composable
internal fun SearchNavigation(
    mainContent: @Composable (onNavigate: (SearchDestination) -> Unit) -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf<SearchDestination?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    val onBack: () -> Unit = { destination = null }

    BackHandler(enabled = destination != null, onBack = onBack)

    SlideOverPageTransition(
        detail = destination,
        preload = SearchDestination.SETTINGS,
        onSwipeBack = onBack,
        rootContent = {
            stateHolder.SaveableStateProvider("main") {
                mainContent { if (destination == null) destination = it }
            }
        },
    ) { page ->
        when (page) {
            SearchDestination.SETTINGS -> SettingsNavigation { onNavigate ->
                SettingScreen(onNavigate = onNavigate, onBackClick = onBack)
            }
        }
    }
}