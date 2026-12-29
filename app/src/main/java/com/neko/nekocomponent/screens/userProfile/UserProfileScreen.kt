package com.neko.nekocomponent.screens.userProfile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.BuildConfig
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.Song
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoProfileCard
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
import dev.shreyaspatil.capturable.controller.rememberCaptureController
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeApi::class)
@Composable
internal fun UserProfileScreen(
    modifier: Modifier = Modifier,
    previewUserProfile: UserProfile? = null,
    onBackClick: () -> Unit = {},
    onUserProfileClick: () -> Unit = {},
    onOpenAppClick: () -> Unit = {},
    onSaveQrClick: () -> Unit = {},
    onCancelQrClick: () -> Unit = {},
    collectionCovers: List<String> = emptyList(),
    collectionSongCount: Int? = null,
    onCollectionClick: (() -> Unit)? = null,
    listeningSummary: ListeningSummary? = null,
    onSongClick: ((Song) -> Unit)? = null,
    onArtistClick: ((ListeningArtist) -> Unit)? = null,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val hazeState = remember { HazeState() }
    val backButtonBackdrop = rememberNekoGlassBackdrop()
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)
    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    val stateHolder = rememberUserProfileStateHolder()
    val captureController = rememberCaptureController()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val userProfileInfo = previewUserProfile ?: stateHolder.currentUser
    var selectedDebugPage by rememberSaveable { mutableStateOf<ProfileDebugPage?>(null) }
    val debugPage = selectedDebugPage.takeIf { BuildConfig.DEBUG }
    val isDebugPreview = debugPage != null
    val isInspection = LocalInspectionMode.current
    val showingLoggedIn = when (debugPage) {
        ProfileDebugPage.LOGGED_IN -> true
        ProfileDebugPage.QR -> false
        null -> userProfileInfo != null
    }
    val showDebugPage: (ProfileDebugPage?) -> Unit = { page ->
        selectedDebugPage = page
        coroutineScope.launch { listState.scrollToItem(0) }
    }

    LaunchedEffect(stateHolder) {
        stateHolder.uiEvents.collect { event ->
            when (event) {
                is UserProfileUiEvent.ShowMessage -> Toast.makeText(
                    context,
                    event.messageRes,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    LaunchedEffect(isDebugPreview, isInspection) {
        if (isDebugPreview || isInspection) {
            stateHolder.cancelQrSession()
        } else {
            stateHolder.restoreSession()
            stateHolder.startQrSessionIfNeeded()
        }
    }

    LaunchedEffect(stateHolder.qrSessionId, stateHolder.selectedMethod, isDebugPreview, isInspection) {
        if (!isDebugPreview && !isInspection) stateHolder.runQrSession()
    }

    NekoCollapsingTitleLayout(
        listState = listState,
        headerHeight = headerHeight,
        bottomInset = safeDrawing.calculateBottomPadding(),
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .trackOverscrollTouch(overscroll)
            .nestedScroll(overscroll),
    ) { titleProgress, contentPadding, contentHeightModifier ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .background(colors.background)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = contentPadding,
        ) {
            item(key = "login_content") {
                Column(
                    modifier = contentHeightModifier,
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_login),
                        progress = titleProgress,
                    )
                    if (BuildConfig.DEBUG) {
                        UserProfileDebugSwitcher(
                            showingLoggedIn = showingLoggedIn,
                            isPreview = isDebugPreview,
                            onToggle = {
                                showDebugPage(
                                    if (showingLoggedIn) ProfileDebugPage.QR
                                    else ProfileDebugPage.LOGGED_IN,
                                )
                            },
                            onExitPreview = { showDebugPage(null) },
                        )
                    }
                    if (debugPage != null) {
                        UserProfileDebugContent(
                            page = debugPage,
                            onShowQr = { showDebugPage(ProfileDebugPage.QR) },
                            onExitPreview = { showDebugPage(null) },
                        )
                    } else if (userProfileInfo == null) {
                        LoginMethodSection(
                            selectedMethod = stateHolder.selectedMethod,
                            onMethodSelected = stateHolder::selectMethod,
                            qrState = stateHolder.qrState,
                            isSavingQr = stateHolder.isSavingQr,
                            captureController = captureController,
                            onSaveQrClick = {
                                onSaveQrClick()
                                coroutineScope.launch {
                                    stateHolder.saveQr {
                                        captureController.captureAsync().await().asAndroidBitmap()
                                    }
                                }
                            },
                            onRefreshQrClick = stateHolder::startQrSession,
                            onOpenAppClick = {
                                onOpenAppClick()
                                stateHolder.openNeteaseCloudMusic()
                            },
                            onCancelQrClick = {
                                onCancelQrClick()
                                stateHolder.cancelQrSession()
                            },
                        )
                    } else {
                        LoggedInSection(
                            userProfileInfo = userProfileInfo,
                            collectionCovers = collectionCovers,
                            collectionSongCount = collectionSongCount,
                            onCollectionClick = onCollectionClick,
                            listeningSummary = listeningSummary,
                            onSongClick = onSongClick,
                            onArtistClick = onArtistClick,
                            onLogoutClick = {
                                coroutineScope.launch {
                                    stateHolder.logout()
                                    listState.scrollToItem(0)
                                }
                            },
                            isLoggingOut = stateHolder.isLoggingOut,
                        )
                    }
                }
            }
        }

        if (isScrolled) {
            NekoProgressiveHazeTopBar(
                hazeState = hazeState,
                isScrolled = true,
                height = headerHeight,
                showBackground = false,
                hazeStyle = HazeStyle(
                    backgroundColor = colors.background,
                    tint = HazeTint(colors.background.copy(alpha = 0.30f)),
                    blurRadius = 24.dp,
                ),
            )
        }

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_login),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@PreviewLightDark
@Composable
private fun UserProfileScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            UserProfileScreen()
        }
    }
}

@PreviewLightDark
@Composable
private fun UserProfileScreenLoggedInPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            UserProfileScreen(
                previewUserProfile = UserProfile(
                    id = "13456789",
                    source = MusicSourceId.NETEASE,
                    nickname = "Miskia",
                    bio = "我将溺死在你的心中",
                ),
                collectionSongCount = 367,
                onCollectionClick = {},
                listeningSummary = previewListeningSummary(),
            )
        }
    }
}
