package com.neko.nekocomponent.data.source.netease

import com.google.gson.Gson
import com.neko.nekocomponent.data.network.ApiException
import com.neko.nekocomponent.data.network.HttpClient
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class NeteaseHttpClient(
    private val authManager: NeteaseAuthManager,
    private val client: OkHttpClient = HttpClient.shared,
) {
    private val gson = Gson()

    suspend fun eapi(apiPath: String, data: Map<String, Any?>): String {
        val header = authManager.buildEapiHeader()
        val payload = LinkedHashMap<String, Any?>(data.size + 2)
        payload.putAll(data)
        payload["header"] = header
        payload["e_r"] = false

        val params = NeteaseCrypto.eapiEncrypt(apiPath, gson.toJson(payload))
        val request = Request.Builder()
            .url(EAPI_BASE + apiPath.removePrefix("/api"))
            .post(FormBody.Builder().add("params", params).build())
            .header("User-Agent", USER_AGENT)
            .header("Cookie", authManager.buildEapiCookie(header))
            .build()

        val response = client.newCall(request).await()
        response.use {
            authManager.saveSetCookies(it.headers("Set-Cookie"))
            val body = it.body?.string().orEmpty()
            if (!it.isSuccessful) throw ApiException(it.code, "HTTP ${it.code}")
            if (body.isEmpty()) throw ApiException(it.code, "空响应")
            return body
        }
    }

    private suspend fun Call.await(): Response = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { this@await.cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (continuation.isActive) continuation.resume(response) else response.close()
            }
        })
    }

    private companion object {
        const val EAPI_BASE = "https://interface.music.163.com/eapi"
        const val USER_AGENT = "NeteaseMusic 9.0.90/5038 (iPhone; iOS 16.2; zh_CN)"
    }
}
