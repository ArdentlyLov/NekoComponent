package com.neko.nekocomponent.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.neko.nekocomponent.screens.home.HomeScreen
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

@Composable
fun HomeNavigation(modifier: Modifier) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val closeSettings: () -> Unit = { showSettings = false }

    BackHandler(enabled = showSettings, onBack = closeSettings)

    SlideOverPageTransition(
        detail = if (showSettings) Unit else null,
        onSwipeBack = closeSettings,
        rootContent = {
            HomeScreen(onSettingsClick = {showSettings =true})
        },
        detailContent = { _ ->
            SettingsNavigation { onNavigate ->
                SettingScreen(
                    onNavigate = onNavigate,
                    onBackClick = closeSettings,
                )
            }
        },
    )
}