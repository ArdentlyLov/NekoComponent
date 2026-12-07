package com.neko.nekocomponent.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.neko.nekocomponent.screens.about.AboutScreen
import com.neko.nekocomponent.screens.audioQuality.AudioQualityScreen
import com.neko.nekocomponent.screens.dataStorage.DataStorageScreen
import com.neko.nekocomponent.screens.lyrics.LyricsScreen
import com.neko.nekocomponent.screens.userInterface.UserInterfaceScreen
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

internal enum class SettingsDestination {
    ABOUT,
    DATASTORAGE,
    LYRICS,
    USER_INTERFACE,
    AUDIO_QUALITY,
}

@Composable
internal fun SettingsNavigation(
    mainContent: @Composable (onNavigate: (SettingsDestination) -> Unit) -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf<SettingsDestination?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    val onBack: () -> Unit = { destination = null }

    BackHandler(enabled = destination != null, onBack = onBack)

    SlideOverPageTransition(
        detail = destination,
        preload = SettingsDestination.ABOUT,
        onSwipeBack = onBack,
        rootContent = {
            stateHolder.SaveableStateProvider("main") {
                mainContent { if (destination == null) destination = it }
            }
        },
    ) { page ->
        when (page) {
            SettingsDestination.ABOUT -> AboutScreen(onBackClick = onBack)
            SettingsDestination.DATASTORAGE -> DataStorageScreen(onBackClick = onBack)
            SettingsDestination.LYRICS -> LyricsScreen(onBackClick = onBack)
            SettingsDestination.USER_INTERFACE -> UserInterfaceScreen(onBackClick = onBack)
            SettingsDestination.AUDIO_QUALITY -> AudioQualityScreen(onBackClick = onBack)
        }
    }
}
