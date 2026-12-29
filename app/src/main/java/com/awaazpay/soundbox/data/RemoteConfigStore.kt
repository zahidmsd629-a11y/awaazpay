package com.awaazpay.soundbox.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class SponsorConfig(
    val enabled: Boolean = true,
    val shopName: String = "Zahid Mobile Zone",
    val location: String = "Mola Khan Sarai",
    val phoneDisplay: String = "0323-9794936",
    val phoneRaw: String = "03239794936",
    val whatsappE164: String = "923239794936",
    val tagline: String = "New & Used Mobiles • Accessories • Easyload • Repairs",
    val headline: String = "Sponsored by",
    val showOnHome: Boolean = true,
    val showOnHisaab: Boolean = true,
    val showOnLink: Boolean = true,
    val showOnWallets: Boolean = true,
    val showOnSettings: Boolean = true,
    val showOnReceipt: Boolean = true
)

data class AnnouncementConfig(
    val enabled: Boolean = true,
    val type: String = "promo", // "promo", "info", "urgent"
    val title: String = "Special Offer at Zahid Mobile Zone!",
    val message: String = "AwaazPay 100% FREE A-to-Z hai! Naye aur purane mobiles, accessories aur repair ke liye Mola Khan Sarai tashreef layein.",
    val ctaLabel: String = "WhatsApp Now",
    val ctaAction: String = "whatsapp" // "whatsapp", "call", "none"
)

data class FreeBadgeConfig(
    val title: String = "100% FREE A-to-Z • Unlimited Voice Alerts",
    val subtitle: String = "No paid plan • PDF, QR Link, Shop Name & Widget sab FREE!"
)

data class UpdateConfig(
    val latestVersionCode: Int = 2,
    val latestVersionName: String = "1.1.0",
    val apkDownloadUrl: String = "https://github.com/zahidmsd629-a11y/awaazpay/raw/main/releases/AwaazPay-v1.1.0-Free.apk",
    val releaseNotes: String = "",
    val forceUpdate: Boolean = false
)

data class RemoteAppConfig(
    val schemaVersion: Int = 1,
    val updatedAt: String = "",
    val sponsor: SponsorConfig = SponsorConfig(),
    val announcement: AnnouncementConfig = AnnouncementConfig(),
    val freeBadge: FreeBadgeConfig = FreeBadgeConfig(),
    val update: UpdateConfig = UpdateConfig()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("schemaVersion", schemaVersion)
        put("updatedAt", updatedAt.ifBlank { "local" })
        put("sponsor", JSONObject().apply {
            put("enabled", sponsor.enabled)
            put("shopName", sponsor.shopName)
            put("location", sponsor.location)
            put("phoneDisplay", sponsor.phoneDisplay)
            put("phoneRaw", sponsor.phoneRaw)
            put("whatsappE164", sponsor.whatsappE164)
            put("tagline", sponsor.tagline)
            put("headline", sponsor.headline)
            put("showOnHome", sponsor.showOnHome)
            put("showOnHisaab", sponsor.showOnHisaab)
            put("showOnLink", sponsor.showOnLink)
            put("showOnWallets", sponsor.showOnWallets)
            put("showOnSettings", sponsor.showOnSettings)
            put("showOnReceipt", sponsor.showOnReceipt)
        })
        put("announcement", JSONObject().apply {
            put("enabled", announcement.enabled)
            put("type", announcement.type)
            put("title", announcement.title)
            put("message", announcement.message)
            put("ctaLabel", announcement.ctaLabel)
            put("ctaAction", announcement.ctaAction)
        })
        put("freeBadge", JSONObject().apply {
            put("title", freeBadge.title)
            put("subtitle", freeBadge.subtitle)
        })
        put("update", JSONObject().apply {
            put("latestVersionCode", update.latestVersionCode)
            put("latestVersionName", update.latestVersionName)
            put("apkDownloadUrl", update.apkDownloadUrl)
            put("releaseNotes", update.releaseNotes)
            put("forceUpdate", update.forceUpdate)
        })
    }

    companion object {
        fun fromJson(raw: String): RemoteAppConfig {
            val root = JSONObject(raw)
            val s = root.optJSONObject("sponsor")
            val a = root.optJSONObject("announcement")
            val f = root.optJSONObject("freeBadge")
            val u = root.optJSONObject("update")
            val def = RemoteAppConfig()
            return RemoteAppConfig(
                schemaVersion = root.optInt("schemaVersion", 1),
                updatedAt = root.optString("updatedAt", ""),
                sponsor = if (s == null) def.sponsor else SponsorConfig(
                    enabled = s.optBoolean("enabled", true),
                    shopName = s.optString("shopName", def.sponsor.shopName),
                    location = s.optString("location", def.sponsor.location),
                    phoneDisplay = s.optString("phoneDisplay", def.sponsor.phoneDisplay),
                    phoneRaw = s.optString("phoneRaw", def.sponsor.phoneRaw),
                    whatsappE164 = s.optString("whatsappE164", def.sponsor.whatsappE164),
                    tagline = s.optString("tagline", def.sponsor.tagline),
                    headline = s.optString("headline", def.sponsor.headline),
                    showOnHome = s.optBoolean("showOnHome", true),
                    showOnHisaab = s.optBoolean("showOnHisaab", true),
                    showOnLink = s.optBoolean("showOnLink", true),
                    showOnWallets = s.optBoolean("showOnWallets", true),
                    showOnSettings = s.optBoolean("showOnSettings", true),
                    showOnReceipt = s.optBoolean("showOnReceipt", true)
                ),
                announcement = if (a == null) def.announcement else AnnouncementConfig(
                    enabled = a.optBoolean("enabled", true),
                    type = a.optString("type", "promo"),
                    title = a.optString("title", def.announcement.title),
                    message = a.optString("message", def.announcement.message),
                    ctaLabel = a.optString("ctaLabel", def.announcement.ctaLabel),
                    ctaAction = a.optString("ctaAction", def.announcement.ctaAction)
                ),
                freeBadge = if (f == null) def.freeBadge else FreeBadgeConfig(
                    title = f.optString("title", def.freeBadge.title),
                    subtitle = f.optString("subtitle", def.freeBadge.subtitle)
                ),
                update = if (u == null) def.update else UpdateConfig(
                    latestVersionCode = u.optInt("latestVersionCode", def.update.latestVersionCode),
                    latestVersionName = u.optString("latestVersionName", def.update.latestVersionName),
                    apkDownloadUrl = u.optString("apkDownloadUrl", def.update.apkDownloadUrl),
                    releaseNotes = u.optString("releaseNotes", ""),
                    forceUpdate = u.optBoolean("forceUpdate", false)
                )
            )
        }
    }
}

class RemoteConfigStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("awaazpay_remote_config", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _config = MutableStateFlow(loadCached())
    val config: StateFlow<RemoteAppConfig> = _config.asStateFlow()

    private val _lastSyncStatus = MutableStateFlow("Using cached / built-in config")
    val lastSyncStatus: StateFlow<String> = _lastSyncStatus.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private fun loadCached(): RemoteAppConfig {
        val raw = prefs.getString(KEY_CONFIG_JSON, null) ?: return RemoteAppConfig()
        return runCatching { RemoteAppConfig.fromJson(raw) }.getOrDefault(RemoteAppConfig())
    }

    fun getAdminPin(): String = prefs.getString(KEY_ADMIN_PIN, DEFAULT_ADMIN_PIN) ?: DEFAULT_ADMIN_PIN

    fun setAdminPin(newPin: String) {
        val cleaned = newPin.trim()
        if (cleaned.length >= 4) {
            prefs.edit().putString(KEY_ADMIN_PIN, cleaned).apply()
        }
    }

    fun getRemoteConfigUrl(): String =
        prefs.getString(KEY_REMOTE_URL, DEFAULT_REMOTE_URL) ?: DEFAULT_REMOTE_URL

    fun setRemoteConfigUrl(url: String) {
        val cleaned = url.trim()
        if (cleaned.startsWith("http")) {
            prefs.edit().putString(KEY_REMOTE_URL, cleaned).apply()
        }
    }

    fun saveLocalOverride(updated: RemoteAppConfig) {
        _config.value = updated
        prefs.edit()
            .putString(KEY_CONFIG_JSON, updated.toJson().toString())
            .putBoolean(KEY_HAS_LOCAL_OVERRIDE, true)
            .apply()
        _lastSyncStatus.value = "Saved locally via Admin Panel"
    }

    fun resetToDefaults() {
        val def = RemoteAppConfig()
        _config.value = def
        prefs.edit()
            .remove(KEY_CONFIG_JSON)
            .putBoolean(KEY_HAS_LOCAL_OVERRIDE, false)
            .apply()
        _lastSyncStatus.value = "Reset to Zahid Mobile Zone defaults"
    }

    fun exportJsonString(): String = _config.value.toJson().toString(2)

    fun refreshFromRemoteAsync(ignoreLocalOverride: Boolean = false) {
        if (_isSyncing.value) return
        if (!ignoreLocalOverride && prefs.getBoolean(KEY_HAS_LOCAL_OVERRIDE, false)) return

        scope.launch {
            _isSyncing.value = true
            val urlStr = getRemoteConfigUrl()
            runCatching {
                val sep = if (urlStr.contains("?")) "&" else "?"
                val url = URL("$urlStr${sep}t=${System.currentTimeMillis()}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val code = conn.responseCode
                if (code == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val parsed = RemoteAppConfig.fromJson(body)
                    _config.value = parsed
                    prefs.edit()
                        .putString(KEY_CONFIG_JSON, body)
                        .putBoolean(KEY_HAS_LOCAL_OVERRIDE, false)
                        .apply()
                    _lastSyncStatus.value = "Synced live from GitHub ✓"
                } else {
                    _lastSyncStatus.value = "Sync failed (HTTP $code)"
                }
                conn.disconnect()
            }.onFailure { err ->
                _lastSyncStatus.value = "Offline — using saved config"
            }
            _isSyncing.value = false
        }
    }

    companion object {
        const val DEFAULT_ADMIN_PIN = "0323"
        const val DEFAULT_REMOTE_URL =
            "https://raw.githubusercontent.com/zahidmsd629-a11y/awaazpay/main/config/app-config.json"

        private const val KEY_CONFIG_JSON = "config_json"
        private const val KEY_ADMIN_PIN = "admin_pin"
        private const val KEY_REMOTE_URL = "remote_url"
        private const val KEY_HAS_LOCAL_OVERRIDE = "has_local_override"
    }
}
