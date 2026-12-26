package com.neko.nekocomponent.screens.userProfile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.shreyaspatil.capturable.controller.CaptureController
import dev.shreyaspatil.capturable.controller.rememberCaptureController

internal enum class LoginMethod(@get:StringRes val labelRes: Int) {
    QR(R.string.login_method_qr),
    PHONE(R.string.login_method_phone),
    COOKIE(R.string.login_method_cookie),
}

internal object LoginTokens {
    val primary = Color(0xFF3D9BFF)
    val success = Color(0xFF34C759)
    @Composable
    fun cardColor(): Color = NekoDesign.colors.surface.copy(alpha = 0.72f)
}

@Composable
internal fun LoginMethodSection(
    selectedMethod: LoginMethod,
    onMethodSelected: (LoginMethod) -> Unit,
    qrState: QrLoginUiState,
    isSavingQr: Boolean,
    captureController: CaptureController,
    onSaveQrClick: () -> Unit,
    onRefreshQrClick: () -> Unit,
    onOpenAppClick: () -> Unit,
    onCancelQrClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.large),
    ) {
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
                selected = selectedMethod,
                onSelected = onMethodSelected,
            )
        }

        when (selectedMethod) {
            LoginMethod.QR -> QrLoginCard(
                qrState = qrState,
                captureController = captureController,
                isSaving = isSavingQr,
                onSaveQrClick = onSaveQrClick,
                onRefreshQrClick = onRefreshQrClick,
                onOpenAppClick = onOpenAppClick,
                onCancelQrClick = onCancelQrClick,
            )

            LoginMethod.PHONE -> LoginMethodPlaceholder(
                text = stringResource(R.string.login_phone_description),
            )

            LoginMethod.COOKIE -> LoginMethodPlaceholder(
                text = stringResource(R.string.login_cookie_description),
            )
        }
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
        color = LoginTokens.cardColor(),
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
                    label = stringResource(method.labelRes),
                    selected = selected == method,
                    onClick = { onSelected(method) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LoginMethodPlaceholder(
    text: String,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing

    NekoCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.cardInset),
        containerColor = LoginTokens.cardColor(),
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
private fun LoginMethodSectionPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            var selectedMethod by remember { mutableStateOf(LoginMethod.QR) }

            LoginMethodSection(
                selectedMethod = selectedMethod,
                onMethodSelected = { selectedMethod = it },
                qrState = QrLoginUiState.Idle,
                isSavingQr = false,
                captureController = rememberCaptureController(),
                onSaveQrClick = {},
                onRefreshQrClick = {},
                onOpenAppClick = {},
                onCancelQrClick = {},
            )
        }
    }
}