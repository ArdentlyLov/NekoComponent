package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.NekoPillButton
import dev.shreyaspatil.capturable.capturable
import dev.shreyaspatil.capturable.controller.CaptureController

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun QrLoginCard(
    captureController: CaptureController,
    isSaving: Boolean,
    onSaveQrClick: () -> Unit,
    onOpenAppClick: () -> Unit,
    onCancelQrClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors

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
                    .capturable(captureController)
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
                NekoPillButton(
                    text = stringResource(
                        if (isSaving) R.string.login_saving_qr else R.string.login_save_qr,
                    ),
                    onClick = onSaveQrClick,
                    containerColor = LoginTokens.primary,
                    contentColor = Color.White,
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
