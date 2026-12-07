package com.neko.nekocomponent.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.IntOffset
import com.neko.nekocomponent.R
import com.neko.nekocomponent.screens.about.AboutScreen
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.catalog.DesignSystemScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import com.neko.nekocomponent.ui.transition.clipSlidingPageToDisplayCorners
import com.neko.nekocomponent.ui.transition.rememberDisplayCornerRadii

@Composable
fun App() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.SETTING) }

    SettingsNavigation { onAboutClick ->
        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach { destination ->
                    item(
                        icon = {
                            Icon(
                                painter = painterResource(destination.icon),
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(destination.label)) },
                        selected = destination == currentDestination,
                        onClick = { currentDestination = destination },
                    )
                }
            },
        ) {
            when (currentDestination) {
                AppDestinations.HOME -> DesignSystemScreen(modifier = Modifier)

                AppDestinations.FAVORITES, AppDestinations.PROFILE -> Text(
                    text = stringResource(R.string.placeholder_page, stringResource(currentDestination.label)),
                    modifier = Modifier.padding(NekoDesign.spacing.pageInset),
                    style = NekoDesign.typography.headlineMedium,
                )

                AppDestinations.SETTING -> SettingScreen(onAboutClick = onAboutClick)
            }
        }
    }
}

private const val SettingsTransitionDurationMillis = 600
private const val SettingsScrimMaxAlpha = 0.35f

@Composable
private fun SettingsNavigation(mainContent: @Composable (onAboutClick: () -> Unit) -> Unit) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = showAbout) {
        showAbout = false
    }

    // The full scaffold slides and dims behind About, so the clip reaches the window edges.
    AnimatedContent(
        targetState = showAbout,
        modifier = Modifier.fillMaxSize().clipToBounds(),
        transitionSpec = {
            val openingAbout = targetState
            val direction = if (openingAbout) SlideDirection.Start else SlideDirection.End
            val slideSpec = tween<IntOffset>(SettingsTransitionDurationMillis)

            // Settings moves only a quarter of the width behind the full-width About page.
            val enter = slideIntoContainer(direction, slideSpec) { offset ->
                if (openingAbout) offset else offset / 4
            }
            val exit = slideOutOfContainer(direction, slideSpec) { offset ->
                if (openingAbout) offset / 4 else offset
            }
            (enter togetherWith exit).apply {
                targetContentZIndex = if (openingAbout) 1f else 0f
            }
        },
        label = "SettingsNavigation",
    ) { isAbout ->
        if (isAbout) {
            val corners = rememberDisplayCornerRadii()
            val aboutTransition = transition
            AboutScreen(
                modifier = Modifier
                    .clipSlidingPageToDisplayCorners(corners) {
                        aboutTransition.isRunning ||
                            aboutTransition.currentState != aboutTransition.targetState
                    }
                    .background(NekoDesign.colors.background),
                onBackClick = { showAbout = false },
            )
        } else {
            val scrimAlpha by transition.animateFloat(
                transitionSpec = { tween(SettingsTransitionDurationMillis) },
                label = "SettingsScrim",
            ) { state ->
                if (state == EnterExitState.Visible) 0f else SettingsScrimMaxAlpha
            }
            stateHolder.SaveableStateProvider("main") {
                Box(
                    Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            drawContent()
                            val alpha = scrimAlpha
                            if (alpha > 0f) drawRect(Color.Black, alpha = alpha)
                        },
                ) {
                    mainContent { showAbout = true }
                }
            }
        }
    }
}

private enum class AppDestinations(
    @get:StringRes val label: Int,
    @get:DrawableRes val icon: Int,
) {
    SETTING(R.string.nav_setting, R.drawable.ic_home),
    HOME(R.string.nav_home, R.drawable.ic_home),
    FAVORITES(R.string.nav_favorites, R.drawable.ic_favorite),
    PROFILE(R.string.nav_profile, R.drawable.ic_account_box),
}

@PreviewScreenSizes
@Composable
private fun NekoComponentAppPreview() {
    NekoComponentTheme(dynamicColor = false) {
        App()
    }
}
