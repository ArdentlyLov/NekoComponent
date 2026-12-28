package com.neko.nekocomponent.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.navigation.HomeDestination
import com.neko.nekocomponent.navigation.HomeNavigation
import com.neko.nekocomponent.navigation.LibraryDestination
import com.neko.nekocomponent.navigation.LibraryNavigation
import com.neko.nekocomponent.navigation.SearchDestination
import com.neko.nekocomponent.navigation.SearchNavigation
import com.neko.nekocomponent.screens.home.HomeScreen
import com.neko.nekocomponent.screens.library.LibraryScreen
import com.neko.nekocomponent.screens.search.SearchScreen
import com.neko.nekocomponent.ui.designsystem.LocalFloatingNavClearance
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.glass.NekoGlassBottomNav
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun App() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    val tabStates = rememberSaveableStateHolder()
    var navClearancePx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val horizontalInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)

    val navBackdrop = rememberNekoGlassBackdrop()

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .nekoGlassSource(navBackdrop)
                .background(NekoDesign.colors.background)
                .windowInsetsPadding(horizontalInsets),
        ) {
            CompositionLocalProvider(
                LocalFloatingNavClearance provides with(density) { navClearancePx.toDp() },
            ) {
                tabStates.SaveableStateProvider(currentDestination.name) {
                    AppPage(currentDestination)
                }
            }
        }

        NekoGlassBottomNav(
            items = AppDestinations.entries,
            selectedItem = currentDestination,
            onSelected = { currentDestination = it },
            backdrop = navBackdrop,
            label = { stringResource(it.label) },
            icon = { destination, iconModifier ->
                Icon(
                    painter = painterResource(destination.icon),
                    contentDescription = null,
                    modifier = iconModifier,
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { navClearancePx = it.height }
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                    ),
                )
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        )
    }
}

@Composable
private fun AppPage(destination: AppDestinations) {
    val topSafeArea = Modifier.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
    )

    when (destination) {
        AppDestinations.HOME -> HomeNavigation { onNavigate ->
            HomeScreen(
                onSettingsClick = { onNavigate(HomeDestination.SETTINGS) },
                onPersonalRadioClick = { onNavigate(HomeDestination.PLAYLIST) },
                onUserProfileClick = { onNavigate(HomeDestination.USERPROFILE)},
            )
        }

        AppDestinations.SEARCH -> SearchNavigation { onNavigate ->
            SearchScreen(
                onSettingsClick = { onNavigate(SearchDestination.SETTINGS) },
            )
        }

        AppDestinations.LIBRARY -> LibraryNavigation { onNavigate ->
            LibraryScreen(
                onSettingsClick = { onNavigate(LibraryDestination.SETTINGS) },
                onMyLikeClick = { onNavigate(LibraryDestination.MY_LIKE_PLAYLIST) },
                onPrivateRadarClick = { onNavigate(LibraryDestination.PRIVATE_RADAR) },
                onDailyRecomClick = { onNavigate(LibraryDestination.DAILY_RECOM) },
                onRecentlyPlayedClick = { onNavigate(LibraryDestination.RECENTLY_PLAYED) },
                onFollowedArtistsClick = { onNavigate(LibraryDestination.FOLLOWED_ARTISTS) },
                onOnlinePlaylistClick = { onNavigate(LibraryDestination.ONLINE_PLAYLIST) },
                onRoamingModeClick = { onNavigate(LibraryDestination.ROAMING_MODE) },
            )
        }
    }
}

private enum class AppDestinations(
    @get:StringRes val label: Int,
    @get:DrawableRes val icon: Int,
) {
    HOME(R.string.nav_home, R.drawable.ic_home),
    LIBRARY(R.string.nav_library, R.drawable.ic_favorite),
    SEARCH(R.string.nav_search, R.drawable.ic_favorite),
}

@PreviewScreenSizes
@Composable
private fun NekoComponentAppPreview() {
    NekoComponentTheme(dynamicColor = false) {
        App()
    }
}
