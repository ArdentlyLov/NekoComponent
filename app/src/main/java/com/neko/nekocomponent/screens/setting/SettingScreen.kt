package com.neko.nekocomponent.screens.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.NekoDesign.spacing
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.ProgressiveHazeTopBar
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun SettingScreen(
    modifier: Modifier = Modifier,
    hazeState: HazeState = remember { HazeState() },
){
    val spacing = NekoDesign.spacing
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
    }

    Box(
        modifier
    ) {
        // column content
        LazyColumn(
            modifier
                .fillMaxSize()
                .padding(
                    start = spacing.pageInset,
                    end = spacing.pageInset,
                )
                .hazeSource(hazeState),
        )
        {
            items(10) {
                Spacer(modifier.height(80.dp))
                Text(
                    text = "stringResource(R.string.nav_setting)",
                    style = NekoDesign.typography.titleMedium,
                )
                Text(
                    text = "stringResource(R.string.nav_setting)",
                    style = NekoDesign.typography.titleMedium,
                )

                NekoCard(modifier = Modifier.fillMaxWidth()){
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        var checked by remember { mutableStateOf(false) }
                        Text("搜索发现", modifier = Modifier.weight(1f))
                        Switch(
                            checked = checked,
                            onCheckedChange = { checked = it },
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        var checked by remember { mutableStateOf(false) }
                        Text("搜索发现", modifier = Modifier.weight(1f))
                        Switch(
                            checked = checked,
                            onCheckedChange = { checked = it },
                        )
                    }
                }
            }
        }

        // progress blur
        ProgressiveHazeTopBar(
            hazeState = hazeState,
            isScrolled = isScrolled,
            title = ""
        )

        // setting title
        Box(
            modifier
                .fillMaxSize()
                .padding(spacing.pageInset)
        ) {
            Text(
                text = stringResource(R.string.nav_setting),
                style = NekoDesign.typography.titleMedium,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface {
            SettingScreen()
        }
    }
}