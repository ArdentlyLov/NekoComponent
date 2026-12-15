package com.neko.nekocomponent.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.screens.playlist.PlaylistTrack
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoDataLoading
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoSearchField
import com.neko.nekocomponent.ui.designsystem.components.NekoTrackRow
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

// search result viewmodel from PlaylistTrack mock data
internal typealias SearchResult = PlaylistTrack

private object SearchRepository {
    suspend fun search(query: String): List<SearchResult> {
        delay(timeMillis = 200)
        val q = query.trim().lowercase()
        return SearchMockData.filter {
            it.title.lowercase().contains(q) || (it.artist.lowercase().contains(q))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchScreen(
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    hazeState: HazeState = remember { HazeState() },
    onBackClick: () -> Unit = {},
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val backButtonBackdrop = rememberNekoGlassBackdrop()
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)

    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    val searchHistory = remember {
        mutableStateListOf(
            "Compose 搜索框",
            "Haze 毛玻璃",
            "Neko 组件",
            "Material 3",
            "Collapsing Title",
            "Kotlin Flow",
            "防抖 debounce",
        )
    }

    fun recordHistory(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        searchHistory.remove(trimmed)
        searchHistory.add(0, trimmed)
        if (searchHistory.size > 10) searchHistory.removeAt(searchHistory.lastIndex)
    }

    LaunchedEffect(query) {
        val q = query.trim()
        if (q.isEmpty()) {
            results = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(timeMillis = 300L)
        results = SearchRepository.search(q)
        isSearching = false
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
        val listContentPadding = PaddingValues(
            start = 0.dp,
            top = contentPadding.calculateTopPadding(),
            end = 0.dp,
            bottom = contentPadding.calculateBottomPadding(),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .background(colors.background)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = listContentPadding,
        ) {
            item(key = "search_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.pageInset),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_search),
                        progress = titleProgress
                    )
                    NekoSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        onSearch = { recordHistory(query) },
                    )
                }
            }
            item(key = "search_content") {
                Column(
                    modifier = contentHeightModifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    when {
                        query.isBlank() -> {
                            if (searchHistory.isNotEmpty()) {
                                SearchHistorySection(
                                    history = searchHistory,
                                    onPick = {
                                        query = it
                                        recordHistory(it)
                                    },
                                    onClear = { searchHistory.clear() },
                                )
                            }
                        }
                        isSearching -> {
                            NekoDataLoading()
                        }
                        results.isEmpty() -> {
                            SearchEmptyResult(query = query)
                        }
                        else -> {
                            SearchResultHeader(count = results.size)
                            Column(modifier = Modifier.fillMaxWidth()) {
                                results.forEachIndexed { index, track ->
                                    NekoTrackRow(
                                        track = track,
                                        onClick = { },
                                        onMoreClick = { },
                                    )
                                    if (index != results.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 54.dp, end = 20.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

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

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_search),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@Composable
private fun SearchHistorySection(
    history: List<String>,
    onPick: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = NekoDesign.spacing.pageInset),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "最近搜索",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "清空",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable(onClick = onClear),
            )
        }

        history.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPick(item) }
                    .padding(
                        vertical = NekoDesign.spacing.medium,
                        horizontal = NekoDesign.spacing.pageInset
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            if (index != history.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 54.dp, end = 20.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}

@Composable
private fun SearchEmptyResult(query: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "没有找到与“$query”相关的结果",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "换个关键词试试",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SearchResultHeader(count: Int, modifier: Modifier = Modifier) {
    Text(
        text = "找到 $count 条结果",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(
            horizontal = NekoDesign.spacing.pageInset,
            vertical = 4.dp,
        ),
    )
}

@PreviewLightDark
@Composable
private fun SearchScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            SearchScreen()
        }
    }
}