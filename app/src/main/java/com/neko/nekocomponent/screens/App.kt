package com.neko.nekocomponent.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.neko.nekocomponent.R
import com.neko.nekocomponent.navigation.SettingsNavigation
import com.neko.nekocomponent.screens.setting.SettingScreen
import com.neko.nekocomponent.ui.catalog.DesignSystemScreen
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun App() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.SETTING) }

    SettingsNavigation { onNavigate ->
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

                AppDestinations.SETTING -> SettingScreen(onNavigate = onNavigate)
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
