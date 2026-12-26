package com.neko.nekocomponent.screens.userProfile

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.neko.nekocomponent.R
import com.neko.nekocomponent.util.saveBitmapToGallery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withContext

internal sealed interface UserProfileUiEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int) : UserProfileUiEvent
}

internal fun interface QrCodeSaver {
    fun save(bitmap: Bitmap)
}

internal fun interface ExternalAppLauncher {
    fun launch(): Boolean
}

@Stable
internal class UserProfileStateHolder(
    private val qrCodeSaver: QrCodeSaver,
    private val externalAppLauncher: ExternalAppLauncher,
) {
    var selectedMethod by mutableStateOf(LoginMethod.QR)
        private set

    var isSavingQr by mutableStateOf(false)
        private set

    private val _uiEvents = Channel<UserProfileUiEvent>(Channel.BUFFERED)
    val uiEvents: Flow<UserProfileUiEvent> = _uiEvents.receiveAsFlow()

    fun selectMethod(method: LoginMethod) {
        selectedMethod = method
    }

    suspend fun saveQr(capture: suspend () -> Bitmap) {
        if (isSavingQr) return
        isSavingQr = true
        try {
            val bitmap = capture()
            withContext(Dispatchers.IO) { qrCodeSaver.save(bitmap) }
            _uiEvents.send(UserProfileUiEvent.ShowMessage(R.string.login_save_qr_success))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiEvents.send(UserProfileUiEvent.ShowMessage(R.string.login_save_qr_failed))
        } finally {
            isSavingQr = false
        }
    }

    fun openNeteaseCloudMusic() {
        if (!externalAppLauncher.launch()) {
            _uiEvents.trySend(UserProfileUiEvent.ShowMessage(R.string.login_open_app_not_installed))
        }
    }
}

@Composable
internal fun rememberUserProfileStateHolder(): UserProfileStateHolder {
    val context = LocalContext.current
    return remember(context) {
        val appContext = context.applicationContext ?: context
        UserProfileStateHolder(
            qrCodeSaver = QrCodeSaver { bitmap ->
                saveBitmapToGallery(bitmap, appContext)
            },
            externalAppLauncher = ExternalAppLauncher {
                launchNeteaseCloudMusic(appContext)
            },
        )
    }
}

private fun launchNeteaseCloudMusic(context: Context): Boolean {
    val intent = context.packageManager
        .getLaunchIntentForPackage(NETEASE_CLOUD_MUSIC_PACKAGE)
        ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }
}

private const val NETEASE_CLOUD_MUSIC_PACKAGE = "com.netease.cloudmusic"
