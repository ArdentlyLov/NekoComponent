package com.neko.nekocomponent.data.model

fun normalizeCoverUrl(raw: String?): String {
    if (raw.isNullOrEmpty()) return ""
    val https = if (raw.startsWith("http://")) "https://" + raw.removePrefix("http://") else raw
    return https.substringBefore('?')
}

fun coverUrlAt(base: String?, px: Int): String {
    val clean = normalizeCoverUrl(base)
    return if (clean.isEmpty()) "" else "$clean?param=${px}y${px}"
}
