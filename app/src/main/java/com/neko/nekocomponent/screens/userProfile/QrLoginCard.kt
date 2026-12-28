package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.NekoPillButton
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import com.neko.nekocomponent.util.QrCodeGenerator
import dev.shreyaspatil.capturable.capturable
import dev.shreyaspatil.capturable.controller.CaptureController
import dev.shreyaspatil.capturable.controller.rememberCaptureController

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun QrLoginCard(
    qrState: QrLoginUiState,
    captureController: CaptureController,
    isSaving: Boolean,
    onSaveQrClick: () -> Unit,
    onRefreshQrClick: () -> Unit,
    onOpenAppClick: () -> Unit,
    onCancelQrClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val qrBitmap = when (qrState) {
        is QrLoginUiState.Ready -> qrState.bitmap
        is QrLoginUiState.Scanned -> qrState.bitmap
        else -> null
    }
    val canSaveQr = isQrSavable(qrState)

    NekoCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.cardInset),
        containerColor = LoginTokens.cardColor(),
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .capturable(captureController),
                    contentAlignment = Alignment.Center,
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.login_qr_content_description),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = stringResource(R.string.login_qr_content_description),
                            tint = Color.Black,
                            modifier = Modifier.fillMaxSize(0.72f),
                        )
                    }
                }

                when (qrState) {
                    QrLoginUiState.Idle -> Unit
                    QrLoginUiState.Loading -> QrStatusOverlay(
                        containerColor = Color.White,
                        contentColor = Color.Black,
                        message = stringResource(R.string.login_qr_loading),
                        showProgress = true,
                    )
                    is QrLoginUiState.Ready -> Unit
                    is QrLoginUiState.Scanned -> QrStatusOverlay(
                        containerColor = Color.Black.copy(alpha = 0.62f),
                        contentColor = Color.White,
                        message = stringResource(R.string.login_qr_scanned),
                    )
                    QrLoginUiState.Expired -> QrStatusOverlay(
                        containerColor = Color.Black.copy(alpha = 0.62f),
                        contentColor = Color.White,
                        message = stringResource(R.string.login_qr_expired),
                        hint = stringResource(R.string.login_qr_tap_refresh),
                        onClick = onRefreshQrClick,
                    )
                    is QrLoginUiState.Error -> QrStatusOverlay(
                        containerColor = Color.Black.copy(alpha = 0.62f),
                        contentColor = Color.White,
                        message = stringResource(qrState.messageRes),
                        hint = stringResource(R.string.login_qr_tap_retry),
                        onClick = onRefreshQrClick,
                    )
                    is QrLoginUiState.Success -> QrStatusOverlay(
                        containerColor = Color.Black.copy(alpha = 0.72f),
                        contentColor = Color.White,
                        message = qrState.nickname.takeIf { it.isNotBlank() }
                            ?.let { stringResource(R.string.login_qr_success_as, it) }
                            ?: stringResource(R.string.login_qr_success),
                        showSuccessIcon = true,
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                NekoPillButton(
                    text = stringResource(
                        if (isSaving) R.string.login_saving_qr else R.string.login_save_qr,
                    ),
                    onClick = onSaveQrClick,
                    containerColor = LoginTokens.primary,
                    contentColor = Color.White,
                    enabled = canSaveQr,
                )
                NekoPillButton(
                    text = stringResource(R.string.login_open_app),
                    onClick = onOpenAppClick,
                    containerColor = colors.onSurface.copy(alpha = 0.08f),
                    contentColor = colors.onSurface,
                )
                NekoPillButton(
                    text = stringResource(R.string.login_cancel_qr),
                    onClick = onCancelQrClick,
                    containerColor = colors.onSurface.copy(alpha = 0.08f),
                    contentColor = colors.onSurface,
                )
            }
        }
    }
}

private fun isQrSavable(state: QrLoginUiState): Boolean =
    state is QrLoginUiState.Ready || state is QrLoginUiState.Scanned

@Composable
private fun QrStatusOverlay(
    containerColor: Color,
    contentColor: Color,
    message: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    showProgress: Boolean = false,
    showSuccessIcon: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val spacing = NekoDesign.spacing
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(spacing.large),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            if (showProgress) {
                CircularProgressIndicator(
                    color = LoginTokens.primary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp),
                )
            }
            if (showSuccessIcon) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = LoginTokens.success,
                    modifier = Modifier.size(42.dp),
                )
            }
            Text(
                text = message,
                style = NekoDesign.typography.bodyMedium,
                color = contentColor,
                textAlign = TextAlign.Center,
            )
            if (hint != null) {
                Text(
                    text = hint,
                    style = NekoDesign.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun QrLoginCardPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            QrLoginCard(
                qrState = QrLoginUiState.Idle,
                captureController = rememberCaptureController(),
                isSaving = false,
                onSaveQrClick = {},
                onRefreshQrClick = {},
                onOpenAppClick = {},
                onCancelQrClick = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun QrLoginCardReadyPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            val loginUrl = "https://music.163.com/login?codekey=preview"
            val bitmap = remember { QrCodeGenerator.generate(loginUrl) }
            QrLoginCard(
                qrState = QrLoginUiState.Ready(loginUrl, bitmap),
                captureController = rememberCaptureController(),
                isSaving = false,
                onSaveQrClick = {},
                onRefreshQrClick = {},
                onOpenAppClick = {},
                onCancelQrClick = {},
            )
        }
    }
}
