package com.neko.nekocomponent.data.network

import kotlinx.coroutines.CancellationException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>

    data class Error(
        val code: Int,
        val message: String,
        val cause: Throwable? = null,
    ) : ApiResult<Nothing>
}

fun <T> ApiResult<T>.getOrNull(): T? = (this as? ApiResult.Success)?.data

fun <T> ApiResult<T>.getOrThrow(): T = when (this) {
    is ApiResult.Success -> data
    is ApiResult.Error -> throw ApiException(code, message, cause)
}

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: ApiException) {
    ApiResult.Error(e.code, e.message ?: "网易云接口异常", e)
} catch (e: Exception) {
    ApiResult.Error(-1, e.message ?: "网络请求失败", e)
}
