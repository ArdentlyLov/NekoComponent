package com.neko.nekocomponent.data.network

import java.io.IOException

class ApiException(
    val code: Int,
    message: String,
    cause: Throwable? = null,
) : IOException(message, cause)
