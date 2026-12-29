package com.awaazpay.soundbox.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class VoiceLanguage(val code: String, val label: String, val nativeLabel: String) {
    URDU("ur", "Urdu", "اردو"),
    ROMAN_URDU("roman", "Roman Urdu", "Roman Urdu"),
    ENGLISH("en", "English", "English");

    companion object {
        fun fromCode(code: String?): VoiceLanguage =
            entries.firstOrNull { it.code == code } ?: ROMAN_URDU
    }
}

enum class LinkRole(val label: String) {
    OFF("Off"),
    OWNER("Owner Phone (Host)"),
    COUNTER("Counter Phone (Speaker)");

    companion object {
        fun fromName(name: String?): LinkRole =
            entries.firstOrNull { it.name == name } ?: OFF
    }
}

data class AppSettings(
    val soundboxEnabled: Boolean = true,
    val guardServiceEnabled: Boolean = true,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.URDU,
    val shopName: String = "",
    val speakShopName: Boolean = true,
    val speakSenderName: Boolean = true,
    val speakWalletName: Boolean = true,
    val announceOutgoing: Boolean = false,
    val chimeEnabled: Boolean = true,
    val volumeBoost: Boolean = true,
    val speechRate: Float = 0.98f,
    val speechPitch: Float = 1.0f,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val enabledWalletIds: Set<String> = WalletRegistry.selectableAlertProviders.map { it.id }.toSet(),
    val linkRole: LinkRole = LinkRole.OFF,
    val linkPin: String = "4829",
    val linkHostAddress: String = "",
    val onboardingCompleted: Boolean = false
)

class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("awaazpay_prefs", Context.MODE_PRIVATE)

    private val defaultWallets: Set<String> =
        WalletRegistry.selectableAlertProviders.map { it.id }.toSet()

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings {
        val pin = prefs.getString("link_pin", null) ?: run {
            val generated = ((1000..9999).random()).toString()
            prefs.edit().putString("link_pin", generated).apply()
            generated
        }
        val savedWallets = prefs.getStringSet("enabled_wallets", null)
        return AppSettings(
            soundboxEnabled = prefs.getBoolean("soundbox_enabled", true),
            guardServiceEnabled = prefs.getBoolean("guard_service_enabled", true),
            voiceLanguage = VoiceLanguage.fromCode(prefs.getString("voice_language", VoiceLanguage.URDU.code)),
            shopName = prefs.getString("shop_name", "") ?: "",
            speakShopName = prefs.getBoolean("speak_shop_name", true),
            speakSenderName = prefs.getBoolean("speak_sender_name", true),
            speakWalletName = prefs.getBoolean("speak_wallet_name", true),
            announceOutgoing = prefs.getBoolean("announce_outgoing", false),
            chimeEnabled = prefs.getBoolean("chime_enabled", true),
            volumeBoost = prefs.getBoolean("volume_boost", true),
            speechRate = prefs.getFloat("speech_rate", 0.98f),
            speechPitch = prefs.getFloat("speech_pitch", 1.0f),
            quietHoursEnabled = prefs.getBoolean("quiet_hours_enabled", false),
            quietStartHour = prefs.getInt("quiet_start_hour", 23),
            quietEndHour = prefs.getInt("quiet_end_hour", 7),
            enabledWalletIds = savedWallets?.toSet() ?: defaultWallets,
            linkRole = LinkRole.fromName(prefs.getString("link_role", LinkRole.OFF.name)),
            linkPin = pin,
            linkHostAddress = prefs.getString("link_host_address", "") ?: "",
            onboardingCompleted = prefs.getBoolean("onboarding_completed", false)
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        save(updated)
    }

    private fun save(s: AppSettings) {
        prefs.edit()
            .putBoolean("soundbox_enabled", s.soundboxEnabled)
            .putBoolean("guard_service_enabled", s.guardServiceEnabled)
            .putString("voice_language", s.voiceLanguage.code)
            .putString("shop_name", s.shopName)
            .putBoolean("speak_shop_name", s.speakShopName)
            .putBoolean("speak_sender_name", s.speakSenderName)
            .putBoolean("speak_wallet_name", s.speakWalletName)
            .putBoolean("announce_outgoing", s.announceOutgoing)
            .putBoolean("chime_enabled", s.chimeEnabled)
            .putBoolean("volume_boost", s.volumeBoost)
            .putFloat("speech_rate", s.speechRate)
            .putFloat("speech_pitch", s.speechPitch)
            .putBoolean("quiet_hours_enabled", s.quietHoursEnabled)
            .putInt("quiet_start_hour", s.quietStartHour)
            .putInt("quiet_end_hour", s.quietEndHour)
            .putStringSet("enabled_wallets", s.enabledWalletIds)
            .putString("link_role", s.linkRole.name)
            .putString("link_pin", s.linkPin)
            .putString("link_host_address", s.linkHostAddress)
            .putBoolean("onboarding_completed", s.onboardingCompleted)
            .apply()
    }

    fun regeneratePin(): String {
        val pin = ((1000..9999).random()).toString()
        update { it.copy(linkPin = pin) }
        return pin
    }

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString("device_id", null)
        if (existing != null) return existing
        val created = UUID.randomUUID().toString().take(12)
        prefs.edit().putString("device_id", created).apply()
        return created
    }
}
