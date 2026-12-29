package com.neko.nekocomponent.screens.userProfile

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.neko.nekocomponent.R
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.data.source.netease.NeteaseSource
import com.neko.nekocomponent.data.source.netease.QrLoginState
import com.neko.nekocomponent.util.QrCodeGenerator
import com.neko.nekocomponent.util.saveBitmapToGallery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withContext

internal sealed interface UserProfileUiEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int) : UserProfileUiEvent
}

internal sealed interface QrLoginUiState {
    data object Idle : QrLoginUiState
    data object Loading : QrLoginUiState
    data class Ready(val loginUrl: String, val bitmap: Bitmap) : QrLoginUiState
    data class Scanned(val loginUrl: String, val bitmap: Bitmap) : QrLoginUiState
    data object Expired : QrLoginUiState
    data class Success(val nickname: String) : QrLoginUiState
    data class Error(@param:StringRes val messageRes: Int) : QrLoginUiState
}

internal fun interface QrCodeSaver {
    fun save(bitmap: Bitmap)
}

internal fun interface ExternalAppLauncher {
    fun launch(): Boolean
}

@Stable
internal class UserProfileStateHolder(
    private val neteaseSource: NeteaseSource,
    private val qrCodeSaver: QrCodeSaver,
    private val externalAppLauncher: ExternalAppLauncher,
    private val qrCodeGenerator: (String) -> Bitmap,
) {
    var selectedMethod by mutableStateOf(LoginMethod.QR)
        private set

    var isSavingQr by mutableStateOf(false)
        private set

    var qrState by mutableStateOf<QrLoginUiState>(QrLoginUiState.Idle)
        private set

    var qrSessionId by mutableIntStateOf(0)
        private set

    var isLoggingOut by mutableStateOf(false)
        private set

    var currentUser by mutableStateOf<UserProfile?>(null)
        private set

    private val _uiEvents = Channel<UserProfileUiEvent>(Channel.BUFFERED)
    val uiEvents: Flow<UserProfileUiEvent> = _uiEvents.receiveAsFlow()

    fun restoreSession() {
        if (currentUser == null) {
            currentUser = neteaseSource.restoreUser()
        }
    }

    suspend fun logout() {
        if (isLoggingOut) return
        isLoggingOut = true
        try {
            // Invalidate active QR polling before clearing the persisted session.
            cancelQrSession()
            withContext(Dispatchers.IO) { neteaseSource.logout() }
            currentUser = null
            selectedMethod = LoginMethod.QR
            startQrSessionIfNeeded()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiEvents.send(UserProfileUiEvent.ShowMessage(R.string.profile_logout_failed))
        } finally {
            isLoggingOut = false
        }
    }

    fun selectMethod(method: LoginMethod) {
        if (selectedMethod == method) return
        selectedMethod = method
        if (method == LoginMethod.QR) {
            startQrSession()
        } else {
            cancelQrSession()
        }
    }

    fun startQrSessionIfNeeded() {
        if (currentUser != null) return
        if (selectedMethod == LoginMethod.QR && qrState is QrLoginUiState.Idle) {
            startQrSession()
        }
    }

    fun startQrSession() {
        qrSessionId++
        // Drop the previous unikey before requesting a new one. This keeps a
        // failed refresh from leaving a stale session available to polling.
        neteaseSource.clearPendingQrLogin()
        qrState = QrLoginUiState.Loading
    }

    fun cancelQrSession() {
        qrSessionId++
        qrState = QrLoginUiState.Idle
        neteaseSource.clearPendingQrLogin()
    }

    suspend fun runQrSession() {
        if (selectedMethod != LoginMethod.QR) return
        if (qrState !is QrLoginUiState.Loading) return
        val sessionId = qrSessionId

        val loginUrl = try {
            neteaseSource.createQrLogin()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (sessionId == qrSessionId) {
                qrState = QrLoginUiState.Error(R.string.login_qr_load_failed)
            }
            return
        }
        if (sessionId != qrSessionId) return

        val bitmap = try {
            withContext(Dispatchers.Default) { qrCodeGenerator(loginUrl) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (sessionId == qrSessionId) {
                qrState = QrLoginUiState.Error(R.string.login_qr_load_failed)
            }
            return
        }
        if (sessionId != qrSessionId) return

        qrState = QrLoginUiState.Ready(loginUrl, bitmap)

        while (sessionId == qrSessionId) {
            delay(POLL_INTERVAL_MS)
            val result = try {
                neteaseSource.pollQrLogin()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                continue
            }
            when (result) {
                QrLoginState.Waiting -> Unit

                QrLoginState.Scanned -> {
                    if (qrState !is QrLoginUiState.Scanned) {
                        qrState = QrLoginUiState.Scanned(loginUrl, bitmap)
                    }
                }

                QrLoginState.Expired -> {
                    if (sessionId == qrSessionId) {
                        qrState = QrLoginUiState.Expired
                        neteaseSource.clearPendingQrLogin()
                    }
                    return
                }

                QrLoginState.Success -> {
                    val user = try {
                        neteaseSource.fetchUserProfile()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        null
                    }
                    if (sessionId == qrSessionId) {
                        currentUser = user
                        qrState = QrLoginUiState.Success(user?.nickname.orEmpty())
                        neteaseSource.clearPendingQrLogin()
                        _uiEvents.send(UserProfileUiEvent.ShowMessage(R.string.login_qr_success))
                    }
                    return
                }
            }
        }
    }

    suspend fun saveQr(capture: suspend () -> Bitmap) {
        if (isSavingQr) return
        val state = qrState
        if (state !is QrLoginUiState.Ready && state !is QrLoginUiState.Scanned) return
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

    private companion object {
        const val POLL_INTERVAL_MS = 2_000L
    }
}

@Composable
internal fun rememberUserProfileStateHolder(): UserProfileStateHolder {
    val context = LocalContext.current
    return remember(context) {
        val appContext = context.applicationContext ?: context
        UserProfileStateHolder(
            neteaseSource = NeteaseSource.create(appContext),

            qrCodeSaver = QrCodeSaver { bitmap ->
                saveBitmapToGallery(bitmap, appContext)
            },

            externalAppLauncher = ExternalAppLauncher {
                launchNeteaseCloudMusic(appContext)
            },

            qrCodeGenerator = { content -> QrCodeGenerator.generate(content) },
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
