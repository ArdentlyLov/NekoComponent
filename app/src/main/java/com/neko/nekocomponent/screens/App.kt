package com.neko.nekocomponent.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.navigation.SettingsNavigation
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.catalog.DesignSystemScreen
import com.neko.nekocomponent.ui.designsystem.LocalFloatingNavClearance
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun App() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.SETTING) }
    val tabStates = rememberSaveableStateHolder()
    var navClearancePx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val horizontalInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)

    Box(Modifier.fillMaxSize().background(NekoDesign.colors.background)) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(horizontalInsets)) {
            CompositionLocalProvider(
                LocalFloatingNavClearance provides with(density) { navClearancePx.toDp() },
            ) {
                tabStates.SaveableStateProvider(currentDestination.name) {
                    AppPage(currentDestination)
                }
            }
        }

        FloatingBottomNav(
            currentDestination = currentDestination,
            onSelect = { currentDestination = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { navClearancePx = it.height },
        )
    }
}

@Composable
private fun AppPage(destination: AppDestinations) {
    val topSafeArea = Modifier.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
    )

    when (destination) {
        AppDestinations.SETTING -> SettingsNavigation { onNavigate ->
            SettingScreen(onNavigate = onNavigate)
        }

        AppDestinations.HOME -> DesignSystemScreen(modifier = topSafeArea)

        AppDestinations.FAVORITES, AppDestinations.PROFILE -> Text(
            text = stringResource(R.string.placeholder_page, stringResource(destination.label)),
            modifier = topSafeArea.padding(NekoDesign.spacing.pageInset),
            style = NekoDesign.typography.headlineMedium,
        )
    }
}

@Composable
private fun FloatingBottomNav(
    currentDestination: AppDestinations,
    onSelect: (AppDestinations) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                ),
            )
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = NekoDesign.colors.surfaceContainerHigh,
        shadowElevation = 8.dp,
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            AppDestinations.entries.forEach { destination ->
                NavigationBarItem(
                    selected = destination == currentDestination,
                    onClick = { onSelect(destination) },
                    icon = {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(destination.label)) },
                )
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
