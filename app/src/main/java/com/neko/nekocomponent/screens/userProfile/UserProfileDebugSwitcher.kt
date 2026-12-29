package com.neko.nekocomponent.screens.userProfile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.neko.nekocomponent.R
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.util.QrCodeGenerator
import dev.shreyaspatil.capturable.controller.rememberCaptureController

internal enum class ProfileDebugPage { QR, LOGGED_IN }

@Composable
internal fun UserProfileDebugSwitcher(
    showingLoggedIn: Boolean,
    isPreview: Boolean,
    onToggle: () -> Unit,
    onExitPreview: () -> Unit,
) {
    NekoCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(
                if (isPreview) R.string.profile_debug_preview_hint else R.string.profile_debug_switch_hint,
            ),
            style = NekoDesign.typography.bodySmall,
            color = NekoDesign.colors.onSurfaceVariant,
        )
        OutlinedButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(
                    if (showingLoggedIn) R.string.profile_debug_show_qr
                    else R.string.profile_debug_show_logged_in,
                ),
            )
        }
        if (isPreview) {
            TextButton(onClick = onExitPreview, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.profile_debug_exit_preview))
            }
        }
    }
}

@Composable
internal fun UserProfileDebugContent(page: ProfileDebugPage, onShowQr: () -> Unit, onExitPreview: () -> Unit) {
    when (page) {
        ProfileDebugPage.LOGGED_IN -> {
            val summary = remember { previewListeningSummary() }
            LoggedInSection(
                userProfileInfo = UserProfile(
                    id = "preview-user",
                    source = MusicSourceId.NETEASE,
                    nickname = "Miskia",
                    bio = stringResource(R.string.profile_debug_sample_bio),
                ),
                collectionSongCount = 367,
                listeningSummary = summary,
                onLogoutClick = onShowQr,
            )
        }
        ProfileDebugPage.QR -> {
            var method by rememberSaveable { mutableStateOf(LoginMethod.QR) }
            val qrState = remember {
                val content = "neko://preview-login"
                QrLoginUiState.Ready(content, QrCodeGenerator.generate(content))
            }
            val context = LocalContext.current
            val showPreviewHint: () -> Unit = {
                Toast.makeText(context, R.string.profile_debug_qr_hint, Toast.LENGTH_SHORT).show()
            }
            Column(verticalArrangement = Arrangement.spacedBy(NekoDesign.spacing.small)) {
                Text(
                    text = stringResource(R.string.profile_debug_qr_hint),
                    style = NekoDesign.typography.bodySmall,
                    color = NekoDesign.colors.onSurfaceVariant,
                )
                LoginMethodSection(
                    selectedMethod = method,
                    onMethodSelected = { method = it },
                    qrState = qrState,
                    isSavingQr = false,
                    captureController = rememberCaptureController(),
                    onSaveQrClick = showPreviewHint,
                    onRefreshQrClick = showPreviewHint,
                    onOpenAppClick = showPreviewHint,
                    onCancelQrClick = onExitPreview,
                )
            }
        }
    }
}
