package com.hist.unlock

import android.content.Context

data class LockConfig(
    val lockMac: String = "",
    val aesKey: String = "",
    val authCode: String = "",
    val keyGroupId: Int = 0,
    val timezoneOffset: Int = 480
) {
    val isConfigured: Boolean
        get() = lockMac.isNotBlank() && aesKey.toByteArray(Charsets.UTF_8).size == 16 &&
                isValidHex(authCode)

    /** Android 蓝牙 API 只认 AA:BB:CC:DD:EE:FF，输入 12 位十六进制时自动补冒号 */
    val canonicalMac: String
        get() {
            val raw = lockMac.trim()
            val hex = raw.filter { it.isLetterOrDigit() }
            return if (hex.length == 12) hex.chunked(2).joinToString(":").uppercase() else raw
        }

    companion object {
        private val HEX_PATTERN = Regex("^([0-9A-Fa-f]{2})+$")

        fun isValidHex(s: String): Boolean = HEX_PATTERN.matches(s.trim())

        fun aesKeyError(key: String): String? =
            if (key.toByteArray(Charsets.UTF_8).size == 16) null else "请仔细核对门锁参数"

        fun authCodeError(code: String): String? =
            if (isValidHex(code)) null else "请仔细核对门锁参数"

        fun keyGroupIdError(text: String): String? {
            val v = text.trim().toIntOrNull() ?: return "请仔细核对门锁参数"
            return if (v in 0..65535) null else "请仔细核对门锁参数"
        }

        fun timezoneOffsetError(text: String): String? {
            val v = text.trim().toIntOrNull() ?: return "请仔细核对门锁参数"
            return if (v in 0..0xFFFFFF) null else "请仔细核对门锁参数"
        }
    }
}

object ConfigStore {
    private const val PREFS = "hist_lock_config"
    private const val KEY_MAC = "lockMac"
    private const val KEY_AES = "aesKey"
    private const val KEY_AUTH = "authCode"
    private const val KEY_GROUP = "keyGroupId"
    private const val KEY_TZ = "timezoneOffset"

    fun load(ctx: Context): LockConfig {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return LockConfig(
            lockMac = p.getString(KEY_MAC, "") ?: "",
            aesKey = p.getString(KEY_AES, "") ?: "",
            authCode = p.getString(KEY_AUTH, "") ?: "",
            keyGroupId = p.getInt(KEY_GROUP, 0),
            timezoneOffset = p.getInt(KEY_TZ, 480)
        )
    }

    fun save(ctx: Context, cfg: LockConfig) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_MAC, cfg.lockMac)
            .putString(KEY_AES, cfg.aesKey)
            .putString(KEY_AUTH, cfg.authCode)
            .putInt(KEY_GROUP, cfg.keyGroupId)
            .putInt(KEY_TZ, cfg.timezoneOffset)
            .apply()
    }
}

object Hex {
    fun decode(s: String): ByteArray =
        s.trim().chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
