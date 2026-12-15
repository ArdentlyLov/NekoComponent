package com.neko.nekocomponent.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.neko.nekocomponent.screens.artists.ArtistsDetailsScreen
import com.neko.nekocomponent.screens.artists.FollowedArtist
import com.neko.nekocomponent.screens.artists.mockArtists
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition

internal enum class ArtistsDestination {
    ARTIST,
}

@Composable
internal fun ArtistsNavigation(
    mainContent: @Composable (onArtistClick: (FollowedArtist) -> Unit) -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf<ArtistsDestination?>(null) }
    var selectedArtistId by rememberSaveable { mutableStateOf<String?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    val onBack: () -> Unit = { destination = null }

    BackHandler(enabled = destination != null, onBack = onBack)

    val selectedArtist = selectedArtistId?.let { id -> mockArtists.firstOrNull { it.id == id } }

    SlideOverPageTransition(
        detail = destination,
        preload = ArtistsDestination.ARTIST,
        onSwipeBack = onBack,
        rootContent = {
            stateHolder.SaveableStateProvider("main") {
                mainContent { artist ->
                    selectedArtistId = artist.id
                    if (destination == null) destination = ArtistsDestination.ARTIST
                }
            }
        },
    ) { page ->
        when (page) {
            ArtistsDestination.ARTIST -> ArtistsDetailsScreen(
                artist = selectedArtist ?: mockArtists.first(),
                onBackClick = onBack,
            )
        }
    }
}
