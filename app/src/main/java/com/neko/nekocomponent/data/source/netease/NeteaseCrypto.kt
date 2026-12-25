package com.neko.nekocomponent.data.source.netease

import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object NeteaseCrypto {
    private const val EAPI_KEY = "e82ckenh8dichen8"
    private const val EAPI_SEPARATOR = "-36cd479b6b5-"
    private const val HEX_CHARS = "0123456789ABCDEF"

    fun eapiEncrypt(apiPath: String, dataJson: String): String {
        val digest = md5("nobody${apiPath}use${dataJson}md5forencrypt")
        val plain = "$apiPath$EAPI_SEPARATOR$dataJson$EAPI_SEPARATOR$digest"
        return aesEcbEncryptHex(plain, EAPI_KEY)
    }

    fun eapiDecrypt(paramsHex: String): String = aesEcbDecryptHex(paramsHex, EAPI_KEY)

    private fun aesEcbEncryptHex(plainText: String, key: String): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES"))
        return cipher.doFinal(plainText.toByteArray(Charsets.UTF_8)).toHex()
    }

    private fun aesEcbDecryptHex(hex: String, key: String): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES"))
        return String(cipher.doFinal(hex.hexToBytes()), Charsets.UTF_8)
    }

    internal fun md5(input: String): String =
        MessageDigest.getInstance("MD5")
            .digest(input.toByteArray(Charsets.UTF_8))
            .toHex()
            .lowercase()

    private fun ByteArray.toHex(): String {
        val out = CharArray(size * 2)
        for (i in indices) {
            val value = this[i].toInt() and 0xFF
            out[i * 2] = HEX_CHARS[value ushr 4]
            out[i * 2 + 1] = HEX_CHARS[value and 0x0F]
        }
        return String(out)
    }

    private fun String.hexToBytes(): ByteArray {
        require(length % 2 == 0) { "hex 长度必须为偶数" }
        return ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }
    }
}
