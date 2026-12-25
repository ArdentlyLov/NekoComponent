package com.neko.nekocomponent.screens.userProfile

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

private enum class LoginMethod(@get:StringRes val label: Int) {
    QR(R.string.login_method_qr),
    PHONE(R.string.login_method_phone),
    COOKIE(R.string.login_method_cookie),
}

private val LoginPrimaryColor = Color(0xFF3D9BFF)

@Composable
internal fun UserProfileScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onUserProfileClick: () -> Unit = {},
    onOpenAppClick: () -> Unit = {},
    onSaveQrClick: () -> Unit = {},
    onCancelQrClick: () -> Unit = {},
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

    var method by remember { mutableStateOf(LoginMethod.QR) }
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

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.smallTitleToCard)) {
                        Text(
                            text = stringResource(R.string.login_method_title),
                            modifier = Modifier
                                .padding(start = spacing.cardInset)
                                .semantics { heading() },
                            style = NekoDesign.typography.titleSmall,
                            color = colors.onSurfaceVariant,
                        )
                        LoginMethodSelector(
                            selected = method,
                            onSelected = { method = it },
                        )
                    }

                    when (method) {
                        LoginMethod.QR -> QrLoginCard(
                            cardColor = cardColor,
                            onOpenAppClick = onOpenAppClick,
                            onSaveQrClick = onSaveQrClick,
                            onCancelQrClick = onCancelQrClick,
                        )

                        LoginMethod.PHONE -> LoginMethodPlaceholder(
                            text = stringResource(R.string.login_phone_description),
                            cardColor = cardColor,
                        )

                        LoginMethod.COOKIE -> LoginMethodPlaceholder(
                            text = stringResource(R.string.login_cookie_description),
                            cardColor = cardColor,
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

@Composable
private fun LoginMethodSelector(
    selected: LoginMethod,
    onSelected: (LoginMethod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = colors.surface.copy(alpha = 0.72f),
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier
                .padding(4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LoginMethod.entries.forEach { method ->
                LoginMethodTab(
                    label = stringResource(method.label),
                    selected = selected == method,
                    onClick = { onSelected(method) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LoginMethodTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NekoDesign.colors
    val containerColor by animateColorAsState(
        targetValue = if (selected) colors.onSurface.copy(alpha = 0.10f) else Color.Transparent,
        label = "login_method_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.onSurface else colors.onSurfaceVariant,
        label = "login_method_content",
    )

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick,
            ),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = NekoDesign.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QrLoginCard(
    cardColor: Color,
    onOpenAppClick: () -> Unit,
    onSaveQrClick: () -> Unit,
    onCancelQrClick: () -> Unit,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors

    NekoCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.cardInset),
        containerColor = cardColor,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Text(
                text = stringResource(R.string.login_qr_description),
                modifier = Modifier.fillMaxWidth(),
                style = NekoDesign.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(NekoDesign.shapes.medium)
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = colors.outlineVariant.copy(alpha = 0.35f),
                        shape = NekoDesign.shapes.medium,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = stringResource(R.string.login_qr_content_description),
                    tint = Color.Black,
                    modifier = Modifier.fillMaxSize(0.72f),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                LoginPillButton(
                    text = stringResource(R.string.login_open_app),
                    onClick = onOpenAppClick,
                    containerColor = LoginPrimaryColor,
                    contentColor = Color.White,
                )
                LoginPillButton(
                    text = stringResource(R.string.login_save_qr),
                    onClick = onSaveQrClick,
                    containerColor = colors.onSurface.copy(alpha = 0.08f),
                    contentColor = colors.onSurface,
                )
                LoginPillButton(
                    text = stringResource(R.string.login_cancel_qr),
                    onClick = onCancelQrClick,
                    containerColor = colors.onSurface.copy(alpha = 0.08f),
                    contentColor = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun LoginPillButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
) {
    val spacing = NekoDesign.spacing

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = spacing.large),
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun LoginMethodPlaceholder(
    text: String,
    cardColor: Color,
) {
    val spacing = NekoDesign.spacing

    NekoCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.cardInset),
        containerColor = cardColor,
    ) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = NekoDesign.typography.bodyMedium,
            color = NekoDesign.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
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
