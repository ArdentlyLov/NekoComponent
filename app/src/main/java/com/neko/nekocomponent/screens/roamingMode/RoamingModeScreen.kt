package com.neko.nekocomponent.screens.roamingMode

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListOption
import com.neko.nekocomponent.ui.designsystem.components.NekoListToggle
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

private enum class DiscoveryLevel(
    @get:StringRes val label: Int,
    @get:StringRes val description: Int,
) {
    FAMILIAR(R.string.roaming_mode_familiar, R.string.roaming_mode_familiar_description),
    BALANCED(R.string.roaming_mode_balanced, R.string.roaming_mode_balanced_description),
    ADVENTUROUS(R.string.roaming_mode_adventurous, R.string.roaming_mode_adventurous_description),
}

private enum class RoamingMood(@get:StringRes val label: Int) {
    LATE_NIGHT(R.string.roaming_mode_mood_late_night),
    FOCUS(R.string.roaming_mode_mood_focus),
    COMMUTE(R.string.roaming_mode_mood_commute),
    RAINY(R.string.roaming_mode_mood_rainy),
    ENERGY(R.string.roaming_mode_mood_energy),
    SLOW(R.string.roaming_mode_mood_slow),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RoamingModeScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onStartRoaming: () -> Unit = {},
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

    var roamingEnabled by remember { mutableStateOf(true) }
    var discovery by remember { mutableStateOf(DiscoveryLevel.BALANCED) }
    var moods by remember { mutableStateOf(setOf(RoamingMood.LATE_NIGHT, RoamingMood.FOCUS)) }
    var steadyTempo by remember { mutableStateOf(false) }
    var liveRecordings by remember { mutableStateOf(false) }
    var skipRecent by remember { mutableStateOf(true) }

    val cardColor = colors.surface.copy(alpha = 0.72f)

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
        ) {
            RoamingBackdrop(modifier = Modifier.fillMaxSize())

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                overscrollEffect = null,
                contentPadding = contentPadding,
            ) {
                item(key = "roaming_content") {
                    Column(
                        modifier = contentHeightModifier,
                        verticalArrangement = Arrangement.spacedBy(spacing.large),
                    ) {
                        NekoCollapsingLargeTitle(
                            text = stringResource(R.string.nav_library_roaming_mode),
                            progress = titleProgress,
                        )

                        RoamingHero(
                            enabled = roamingEnabled,
                            onEnabledChange = { roamingEnabled = it },
                        )

                        NekoSectionCard(
                            title = stringResource(R.string.roaming_mode_discovery),
                            containerColor = cardColor,
                        ) {
                            Column(modifier = Modifier.selectableGroup()) {
                                DiscoveryLevel.entries.forEachIndexed { index, level ->
                                    if (index > 0) NekoListDivider(alignEndToChevron = false)
                                    NekoListOption(
                                        title = stringResource(level.label),
                                        subTitle = stringResource(level.description),
                                        selected = discovery == level,
                                        onClick = { discovery = level },
                                    )
                                }
                            }
                        }

                        NekoSectionCard(
                            title = stringResource(R.string.roaming_mode_mood),
                            containerColor = cardColor,
                        ) {
                            FlowRow(
                                modifier = Modifier.padding(spacing.cardInset),
                                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                                verticalArrangement = Arrangement.spacedBy(spacing.small),
                            ) {
                                RoamingMood.entries.forEach { mood ->
                                    val selected = mood in moods
                                    RoamingMoodChip(
                                        label = stringResource(mood.label),
                                        selected = selected,
                                        onToggle = {
                                            moods = if (selected) moods - mood else moods + mood
                                        },
                                    )
                                }
                            }
                        }

                        NekoSectionCard(
                            title = stringResource(R.string.roaming_mode_tuning),
                            containerColor = cardColor,
                        ) {
                            NekoListToggle(
                                title = stringResource(R.string.roaming_mode_keep_tempo),
                                checked = steadyTempo,
                                onCheckedChange = { steadyTempo = it },
                            )
                            NekoListDivider()
                            NekoListToggle(
                                title = stringResource(R.string.roaming_mode_include_live),
                                checked = liveRecordings,
                                onCheckedChange = { liveRecordings = it },
                            )
                            NekoListDivider()
                            NekoListToggle(
                                title = stringResource(R.string.roaming_mode_skip_recent),
                                checked = skipRecent,
                                onCheckedChange = { skipRecent = it },
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.small),
                        ) {
                            Button(
                                onClick = onStartRoaming,
                                enabled = roamingEnabled,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.onSurface,
                                    contentColor = colors.surface,
                                    disabledContainerColor = colors.onSurface.copy(alpha = 0.12f),
                                    disabledContentColor = colors.onSurface.copy(alpha = 0.38f),
                                ),
                                contentPadding = PaddingValues(horizontal = spacing.large),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TravelExplore,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(spacing.small))
                                Text(
                                    text = stringResource(R.string.roaming_mode_start),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }

                            Text(
                                text = stringResource(R.string.roaming_mode_footnote),
                                style = NekoDesign.typography.bodySmall,
                                color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                            )
                        }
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
            text = stringResource(R.string.nav_library_roaming_mode),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@Composable
private fun RoamingHero(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
) {
    val colors = NekoDesign.colors
    val spacing = NekoDesign.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoamingStatusPill(enabled = enabled)
            Spacer(Modifier.weight(1f))
            Switch(
                checked = enabled,
                onCheckedChange = onEnabledChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onPrimary,
                    checkedTrackColor = colors.primary,
                    uncheckedThumbColor = colors.surface,
                    uncheckedTrackColor = colors.onSurface.copy(alpha = 0.14f),
                ),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            Text(
                text = stringResource(R.string.roaming_mode_headline),
                style = NekoDesign.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
            )
            Text(
                text = stringResource(R.string.roaming_mode_description),
                style = NekoDesign.typography.bodyLarge,
                color = colors.onSurfaceVariant.copy(alpha = 0.85f),
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.roaming_mode_stat_tracks),
                style = NekoDesign.typography.labelMedium,
                color = colors.onSurfaceVariant.copy(alpha = 0.72f),
            )
            Spacer(Modifier.width(spacing.small))
            Box(
                modifier = Modifier
                    .size(3.dp)
                    .background(colors.onSurfaceVariant.copy(alpha = 0.4f), CircleShape),
            )
            Spacer(Modifier.width(spacing.small))
            Text(
                text = stringResource(R.string.roaming_mode_stat_updated),
                style = NekoDesign.typography.labelMedium,
                color = colors.onSurfaceVariant.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun RoamingStatusPill(enabled: Boolean) {
    val colors = NekoDesign.colors

    Surface(
        shape = CircleShape,
        color = colors.surface.copy(alpha = 0.55f),
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RoamingStatusDot(enabled = enabled, color = colors.primary)
            Text(
                text = stringResource(
                    if (enabled) R.string.roaming_mode_status_on else R.string.roaming_mode_status_off,
                ),
                style = NekoDesign.typography.labelSmall.copy(letterSpacing = 1.sp),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun RoamingStatusDot(enabled: Boolean, color: Color) {
    val dotAlpha = if (enabled) {
        val transition = rememberInfiniteTransition(label = "roaming_status")
        val pulse by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "roaming_status_alpha",
        )
        pulse
    } else {
        0.4f
    }

    Box(
        modifier = Modifier
            .size(6.dp)
            .alpha(dotAlpha)
            .background(color, CircleShape),
    )
}

@Composable
private fun RoamingMoodChip(
    label: String,
    selected: Boolean,
    onToggle: () -> Unit,
) {
    val colors = NekoDesign.colors
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.surfaceVariant,
        label = "roaming_mood_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        label = "roaming_mood_content",
    )

    Surface(
        modifier = Modifier.toggleable(
            value = selected,
            role = Role.Checkbox,
            onValueChange = { onToggle() },
        ),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = NekoDesign.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun RoamingBackdrop(modifier: Modifier = Modifier) {
    val colors = NekoDesign.colors

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val ink = colors.onPrimaryContainer

        drawRect(
            brush = Brush.verticalGradient(
                0f to colors.primaryContainer,
                0.42f to colors.primaryContainer.copy(alpha = 0.32f),
                0.82f to Color.Transparent,
            ),
        )

        val topGlow = Offset(width * 0.86f, height * 0.04f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.tertiaryContainer.copy(alpha = 0.75f),
                    Color.Transparent,
                ),
                center = topGlow,
                radius = width * 0.9f,
            ),
            radius = width * 0.9f,
            center = topGlow,
        )

        val topOrbit = Offset(width * 0.98f, height * 0.06f)
        drawCircle(
            color = ink.copy(alpha = 0.04f),
            radius = width * 0.98f,
            center = topOrbit,
        )
        listOf(0.30f, 0.48f, 0.66f, 0.84f, 1.02f).forEach { fraction ->
            drawCircle(
                color = ink.copy(alpha = 0.11f),
                radius = width * fraction,
                center = topOrbit,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        val sideOrbit = Offset(width * 1.02f, height * 0.52f)
        listOf(0.40f, 0.62f, 0.84f).forEach { fraction ->
            drawCircle(
                color = ink.copy(alpha = 0.055f),
                radius = width * fraction,
                center = sideOrbit,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        val bottomGlow = Offset(width * 0.04f, height * 0.96f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.secondaryContainer.copy(alpha = 0.45f),
                    Color.Transparent,
                ),
                center = bottomGlow,
                radius = width * 0.72f,
            ),
            radius = width * 0.72f,
            center = bottomGlow,
        )

        val bottomOrbit = Offset(width * 0.02f, height * 0.98f)
        listOf(0.34f, 0.56f, 0.78f).forEach { fraction ->
            drawCircle(
                color = ink.copy(alpha = 0.07f),
                radius = width * fraction,
                center = bottomOrbit,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        drawCircle(
            color = ink.copy(alpha = 0.30f),
            radius = 2.dp.toPx(),
            center = Offset(topOrbit.x - width * 0.34f, topOrbit.y + width * 0.34f),
        )
        drawCircle(
            color = ink.copy(alpha = 0.20f),
            radius = 1.5.dp.toPx(),
            center = Offset(topOrbit.x - width * 0.47f, topOrbit.y + width * 0.47f),
        )
    }
}

@PreviewLightDark
@Composable
private fun RoamingModeScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            RoamingModeScreen()
        }
    }
}
