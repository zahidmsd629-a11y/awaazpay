package com.awaazpay.soundbox.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.awaazpay.soundbox.data.AppSettings
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.VoiceLanguage
import com.awaazpay.soundbox.data.WalletRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

class VoiceAnnouncer(private val context: Context) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var ready = false

    private val pendingQueue = ArrayDeque<QueuedSpeech>()

    private val _urduVoiceAvailable = MutableStateFlow(false)
    val urduVoiceAvailable: StateFlow<Boolean> = _urduVoiceAvailable.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private data class QueuedSpeech(
        val text: String,
        val language: VoiceLanguage,
        val settings: AppSettings,
        val isIncoming: Boolean
    )

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }
            })
            checkUrduSupport()
            flushQueue()
        }
    }

    private fun checkUrduSupport() {
        val engine = tts ?: return
        val result = engine.isLanguageAvailable(Locale("ur", "PK"))
        val urGeneric = engine.isLanguageAvailable(Locale("ur"))
        _urduVoiceAvailable.value = result >= TextToSpeech.LANG_AVAILABLE || urGeneric >= TextToSpeech.LANG_AVAILABLE
    }

    fun isQuietHoursNow(settings: AppSettings): Boolean {
        if (!settings.quietHoursEnabled) return false
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = settings.quietStartHour
        val end = settings.quietEndHour
        return if (start <= end) {
            hour in start until end
        } else {
            hour >= start || hour < end
        }
    }

    fun announceTransaction(
        tx: PaymentTransaction,
        settings: AppSettings,
        forceSpeak: Boolean = false
    ) {
        if (!forceSpeak) {
            if (!settings.soundboxEnabled) return
            if (!tx.isIncoming && !settings.announceOutgoing) return
            if (isQuietHoursNow(settings)) return
        }

        val message = buildAnnouncementText(tx, settings)
        enqueue(message, settings.voiceLanguage, settings, tx.isIncoming)
    }

    fun speakSample(settings: AppSettings) {
        val sample = PaymentTransaction(
            amount = 1500.0,
            direction = "INCOMING",
            walletId = "easypaisa",
            walletName = "Easypaisa",
            partyName = "Muhammad Ali",
            source = "SIMULATED"
        )
        announceTransaction(sample, settings, forceSpeak = true)
    }

    fun buildAnnouncementText(tx: PaymentTransaction, settings: AppSettings): String {
        val whole = tx.amount.roundToLong()
        val hasDecimals = kotlin.math.abs(tx.amount - whole) >= 0.01
        val amountText = if (hasDecimals) String.format(Locale.US, "%.2f", tx.amount) else whole.toString()
        val provider = WalletRegistry.findById(tx.walletId)
        val shopPrefix = if (settings.speakShopName && settings.shopName.isNotBlank()) {
            settings.shopName.trim()
        } else {
            ""
        }

        // Fallback gracefully to Roman Urdu pronunciation if phone lacks Urdu TTS pack
        val effectiveLang = if (settings.voiceLanguage == VoiceLanguage.URDU && !_urduVoiceAvailable.value) {
            VoiceLanguage.ROMAN_URDU
        } else {
            settings.voiceLanguage
        }

        return when (effectiveLang) {
            VoiceLanguage.URDU -> buildString {
                if (shopPrefix.isNotEmpty()) append("$shopPrefix۔ ")
                if (settings.speakWalletName) append("${provider.urduName} پر ")
                if (tx.isIncoming) {
                    append("$amountText روپے موصول ہوئے۔")
                } else {
                    append("$amountText روپے بھیجے گئے۔")
                }
                if (settings.speakSenderName && tx.partyName.isNotBlank()) {
                    if (tx.isIncoming) append(" بھیجنے والے: ${tx.partyName}۔")
                    else append(" وصول کرنے والے: ${tx.partyName}۔")
                }
            }

            VoiceLanguage.ROMAN_URDU -> buildString {
                if (shopPrefix.isNotEmpty()) append("$shopPrefix. ")
                if (settings.speakWalletName) append("${provider.displayName} par ")
                if (tx.isIncoming) {
                    append("$amountText rupay wasool huey.")
                } else {
                    append("$amountText rupay bhejay gaye.")
                }
                if (settings.speakSenderName && tx.partyName.isNotBlank()) {
                    if (tx.isIncoming) append(" ${tx.partyName} ki taraf se.")
                    else append(" ${tx.partyName} ko.")
                }
            }

            VoiceLanguage.ENGLISH -> buildString {
                if (shopPrefix.isNotEmpty()) append("$shopPrefix. ")
                if (tx.isIncoming) {
                    append("Received $amountText rupees")
                } else {
                    append("Sent $amountText rupees")
                }
                if (settings.speakWalletName) {
                    if (tx.isIncoming) append(" on ${provider.displayName}")
                    else append(" from ${provider.displayName}")
                }
                if (settings.speakSenderName && tx.partyName.isNotBlank()) {
                    if (tx.isIncoming) append(" from ${tx.partyName}")
                    else append(" to ${tx.partyName}")
                }
                append(".")
            }
        }
    }

    private fun enqueue(
        text: String,
        language: VoiceLanguage,
        settings: AppSettings,
        isIncoming: Boolean
    ) {
        if (!ready) {
            synchronized(pendingQueue) {
                pendingQueue.addLast(QueuedSpeech(text, language, settings, isIncoming))
            }
            initTts()
            return
        }
        scope.launch {
            speakNow(text, language, settings, isIncoming)
        }
    }

    private fun flushQueue() {
        val items = mutableListOf<QueuedSpeech>()
        synchronized(pendingQueue) {
            while (pendingQueue.isNotEmpty()) items.add(pendingQueue.removeFirst())
        }
        if (items.isNotEmpty()) {
            scope.launch {
                for (item in items) {
                    speakNow(item.text, item.language, item.settings, item.isIncoming)
                }
            }
        }
    }

    private fun speakNow(
        text: String,
        language: VoiceLanguage,
        settings: AppSettings,
        isIncoming: Boolean
    ) {
        val engine = tts ?: return

        if (settings.volumeBoost) {
            runCatching {
                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val target = (maxVol * 0.85f).toInt().coerceAtLeast(1)
                if (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) < target) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                }
            }
        }

        if (settings.chimeEnabled) {
            ChimePlayer.playPaymentChime(isIncoming)
        }

        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )

        val targetLocale = when {
            language == VoiceLanguage.URDU && _urduVoiceAvailable.value -> Locale("ur", "PK")
            language == VoiceLanguage.ROMAN_URDU -> Locale("en", "IN").takeIf {
                engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE
            } ?: Locale("en", "GB")
            else -> Locale("en", "US")
        }

        engine.language = targetLocale
        engine.setSpeechRate(settings.speechRate.coerceIn(0.6f, 1.5f))
        engine.setPitch(settings.speechPitch.coerceIn(0.7f, 1.4f))

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, if (settings.volumeBoost) 1.0f else 0.8f)
        }
        engine.speak(text, TextToSpeech.QUEUE_ADD, params, UUID.randomUUID().toString())
    }

    fun openInstallTtsVoiceData() {
        runCatching {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
            ready = false
        }
    }
}
