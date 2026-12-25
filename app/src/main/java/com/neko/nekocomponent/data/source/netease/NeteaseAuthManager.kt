package com.neko.nekocomponent.data.source.netease

import android.content.Context
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.UserProfile
import java.net.URLEncoder

class NeteaseAuthManager(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun cookie(name: String): String = prefs.getString(name, "").orEmpty()

    fun saveCookie(name: String, value: String) {
        if (name in SENSITIVE_COOKIES) {
            prefs.edit().putString(name, value).apply()
        }
    }

    fun saveSetCookies(headers: List<String>) {
        headers.forEach { header ->
            header.split(";").forEach { part ->
                val kv = part.trim().split("=", limit = 2)
                if (kv.size == 2) saveCookie(kv[0].trim(), kv[1].trim())
            }
        }
    }

    fun saveBodyCookie(bodyCookie: String) {
        bodyCookie.split(Regex("[\\r\\n]+")).forEach { line ->
            line.split(";").forEach { part ->
                val kv = part.trim().split("=", limit = 2)
                if (kv.size == 2) saveCookie(kv[0].trim(), kv[1].trim())
            }
        }
    }

    fun hasSession(): Boolean = cookie(MUSIC_U).isNotEmpty()

    fun buildEapiHeader(): Map<String, String> {
        val now = System.currentTimeMillis()
        val header = linkedMapOf(
            "osver" to "16.2",
            "deviceId" to DEVICE_ID,
            "os" to "iPhone OS",
            "appver" to "9.0.90",
            "versioncode" to "140",
            "mobilename" to "",
            "buildver" to (now / 1000).toString(),
            "resolution" to "1920x1080",
            "__csrf" to cookie("__csrf"),
            "channel" to "distribution",
            "requestId" to "${now}_${(0..999).random().toString().padStart(4, '0')}",
        )
        val musicU = cookie(MUSIC_U)
        if (musicU.isNotEmpty()) header[MUSIC_U] = musicU
        return header
    }

    fun buildEapiCookie(header: Map<String, String>): String =
        header.entries.joinToString("; ") { (key, value) ->
            "$key=${URLEncoder.encode(value, "UTF-8")}"
        }

    fun saveUser(user: UserProfile) {
        prefs.edit()
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_NICKNAME, user.nickname)
            .putString(KEY_AVATAR, user.avatarUrl)
            .apply()
    }

    fun currentUser(): UserProfile? {
        val id = prefs.getString(KEY_USER_ID, null)?.takeIf { it.isNotBlank() } ?: return null
        return UserProfile(
            id = id,
            source = MusicSourceId.NETEASE,
            nickname = prefs.getString(KEY_NICKNAME, "未知").orEmpty(),
            avatarUrl = prefs.getString(KEY_AVATAR, "").orEmpty(),
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "netease_session"
        const val DEVICE_ID = "YD-6gSuGTb9GtBBAxBFREKSr5iHhqcFWr6U"
        const val MUSIC_U = "MUSIC_U"
        const val KEY_USER_ID = "user_id"
        const val KEY_NICKNAME = "nickname"
        const val KEY_AVATAR = "avatar"
        val SENSITIVE_COOKIES = setOf("MUSIC_U", "__csrf", "MUSIC_A", "NMTID", "WNMCID")
    }
}
