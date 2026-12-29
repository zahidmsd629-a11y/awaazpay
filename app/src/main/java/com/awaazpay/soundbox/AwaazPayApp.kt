package com.awaazpay.soundbox

import android.app.Application
import com.awaazpay.soundbox.audio.VoiceAnnouncer
import com.awaazpay.soundbox.data.AppDatabase
import com.awaazpay.soundbox.data.PaymentRepository
import com.awaazpay.soundbox.data.RemoteConfigStore
import com.awaazpay.soundbox.data.SettingsStore
import com.awaazpay.soundbox.link.CounterLinkManager
import com.awaazpay.soundbox.service.PaymentGuardService
import com.awaazpay.soundbox.widget.TodaySummaryWidget

class AwaazPayApp : Application() {

    lateinit var database: AppDatabase
        private set
    lateinit var repository: PaymentRepository
        private set
    lateinit var settingsStore: SettingsStore
        private set
    lateinit var remoteConfigStore: RemoteConfigStore
        private set
    lateinit var voiceAnnouncer: VoiceAnnouncer
        private set
    lateinit var counterLinkManager: CounterLinkManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.get(this)
        repository = PaymentRepository(database.paymentDao())
        settingsStore = SettingsStore(this)
        remoteConfigStore = RemoteConfigStore(this)
        voiceAnnouncer = VoiceAnnouncer(this)
        counterLinkManager = CounterLinkManager(this, repository, settingsStore, voiceAnnouncer)

        val currentSettings = settingsStore.settings.value
        if (currentSettings.guardServiceEnabled && currentSettings.soundboxEnabled) {
            PaymentGuardService.startIfPermitted(this)
        }
        counterLinkManager.syncWithSettings(currentSettings)
        remoteConfigStore.refreshFromRemoteAsync()
        TodaySummaryWidget.requestRefresh(this)
    }

    companion object {
        @Volatile
        private var instance: AwaazPayApp? = null

        fun get(): AwaazPayApp = requireNotNull(instance) { "AwaazPayApp not initialized" }
    }
}
