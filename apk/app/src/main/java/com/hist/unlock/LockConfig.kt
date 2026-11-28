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
        get() = isValidMac(lockMac) && aesKey.toByteArray(Charsets.UTF_8).size == 16 &&
                isValidHex(authCode)

    /** 归一化为 12 位小写十六进制，供 bleak 之外的场景展示与存储 */
    val normalizedMac: String
        get() = normalizeMac(lockMac)

    /** Android 蓝牙 API 只认 AA:BB:CC:DD:EE:FF 这种带冒号的写法 */
    val canonicalMac: String
        get() = normalizedMac.chunked(2).joinToString(":").uppercase()

    companion object {
        private val MAC_PATTERN = Regex("^[0-9A-Fa-f]{12}$")
        private val HEX_PATTERN = Regex("^([0-9A-Fa-f]{2})+$")

        fun normalizeMac(mac: String): String =
            mac.filter { it.isLetterOrDigit() }.lowercase()

        fun isValidMac(mac: String): Boolean = MAC_PATTERN.matches(normalizeMac(mac))

        fun isValidHex(s: String): Boolean = HEX_PATTERN.matches(s.trim())

        fun macError(mac: String): String? =
            if (isValidMac(mac)) null else "请仔细核对门锁参数"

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
