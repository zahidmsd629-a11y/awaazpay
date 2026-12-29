package com.awaazpay.soundbox.ui.state

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.awaazpay.soundbox.AwaazPayApp
import com.awaazpay.soundbox.data.AppSettings
import com.awaazpay.soundbox.data.DailySummary
import com.awaazpay.soundbox.data.LinkRole
import com.awaazpay.soundbox.data.PaymentRepository
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.RemoteAppConfig
import com.awaazpay.soundbox.data.TxDirection
import com.awaazpay.soundbox.data.TxSource
import com.awaazpay.soundbox.data.VoiceLanguage
import com.awaazpay.soundbox.data.WalletBreakdown
import com.awaazpay.soundbox.data.WalletRegistry
import com.awaazpay.soundbox.export.PdfReportGenerator
import com.awaazpay.soundbox.link.LinkStatus
import com.awaazpay.soundbox.service.PaymentGuardService
import com.awaazpay.soundbox.util.PermissionUtils
import com.awaazpay.soundbox.widget.TodaySummaryWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PermissionHealth(
    val notificationListenerEnabled: Boolean = false,
    val postNotificationsGranted: Boolean = false,
    val ignoringBatteryOptimizations: Boolean = false
) {
    val allHealthy: Boolean
        get() = notificationListenerEnabled && postNotificationsGranted && ignoringBatteryOptimizations
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AwaazPayApp
    private val repo = app.repository
    private val settingsStore = app.settingsStore
    private val remoteConfigStore = app.remoteConfigStore
    private val voice = app.voiceAnnouncer
    private val linker = app.counterLinkManager

    val settings: StateFlow<AppSettings> = settingsStore.settings
    val remoteConfig: StateFlow<RemoteAppConfig> = remoteConfigStore.config
    val remoteSyncStatus: StateFlow<String> = remoteConfigStore.lastSyncStatus
    val isRemoteSyncing: StateFlow<Boolean> = remoteConfigStore.isSyncing
    val urduVoiceAvailable: StateFlow<Boolean> = voice.urduVoiceAvailable
    val isSpeaking: StateFlow<Boolean> = voice.isSpeaking
    val linkStatus: StateFlow<LinkStatus> = linker.status

    val allTransactions: StateFlow<List<PaymentTransaction>> = repo.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTransactions: StateFlow<List<PaymentTransaction>> = allTransactions
        .map { list ->
            val start = PaymentRepository.startOfTodayMillis()
            list.filter { it.timestamp >= start }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySummary: StateFlow<DailySummary> = todayTransactions
        .map { PaymentRepository.summarize(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailySummary())

    val todayBreakdown: StateFlow<List<WalletBreakdown>> = todayTransactions
        .map { PaymentRepository.breakdownByWallet(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _permissions = MutableStateFlow(readPermissions(application))
    val permissions: StateFlow<PermissionHealth> = _permissions.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun refreshPermissions() {
        _permissions.value = readPermissions(getApplication())
    }

    private fun readPermissions(context: Context): PermissionHealth = PermissionHealth(
        notificationListenerEnabled = PermissionUtils.isNotificationListenerEnabled(context),
        postNotificationsGranted = PermissionUtils.hasPostNotificationsPermission(context),
        ignoringBatteryOptimizations = PermissionUtils.isIgnoringBatteryOptimizations(context)
    )

    fun toggleSoundbox(enabled: Boolean) {
        settingsStore.update { it.copy(soundboxEnabled = enabled) }
        val updated = settingsStore.settings.value
        if (enabled && updated.guardServiceEnabled) {
            PaymentGuardService.startIfPermitted(getApplication())
        } else if (!enabled) {
            PaymentGuardService.stop(getApplication())
        }
        showToast(if (enabled) "Soundbox voice alerts ON" else "Soundbox voice alerts PAUSED")
    }

    fun toggleGuardService(enabled: Boolean) {
        settingsStore.update { it.copy(guardServiceEnabled = enabled) }
        if (enabled && settingsStore.settings.value.soundboxEnabled) {
            PaymentGuardService.startIfPermitted(getApplication())
        } else {
            PaymentGuardService.stop(getApplication())
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        settingsStore.update(transform)
    }

    fun setVoiceLanguage(lang: VoiceLanguage) {
        settingsStore.update { it.copy(voiceLanguage = lang) }
    }

    fun toggleWallet(walletId: String) {
        settingsStore.update { s ->
            val next = s.enabledWalletIds.toMutableSet()
            if (walletId in next) next.remove(walletId) else next.add(walletId)
            s.copy(enabledWalletIds = next)
        }
    }

    fun setAllWallets(enabled: Boolean) {
        val next = if (enabled) WalletRegistry.selectableAlertProviders.map { it.id }.toSet() else emptySet()
        settingsStore.update { it.copy(enabledWalletIds = next) }
    }

    fun speakSample() {
        voice.speakSample(settingsStore.settings.value)
    }

    fun replayTransaction(tx: PaymentTransaction) {
        voice.announceTransaction(tx, settingsStore.settings.value, forceSpeak = true)
    }

    fun openInstallUrduVoice() {
        voice.openInstallTtsVoiceData()
    }

    fun addManualEntry(
        amount: Double,
        direction: TxDirection,
        walletId: String,
        partyName: String,
        note: String,
        announce: Boolean
    ) {
        if (amount <= 0.0) {
            showToast("Enter a valid amount greater than 0")
            return
        }
        val provider = WalletRegistry.findById(walletId)
        viewModelScope.launch {
            val tx = PaymentTransaction(
                amount = amount,
                direction = direction.name,
                walletId = provider.id,
                walletName = provider.displayName,
                partyName = partyName.trim(),
                note = note.trim(),
                source = TxSource.MANUAL.name,
                announced = announce
            )
            val id = repo.insertWithDedup(tx) ?: return@launch
            val saved = tx.copy(id = id)
            val s = settingsStore.settings.value
            if (announce) {
                voice.announceTransaction(saved, s, forceSpeak = true)
            }
            linker.broadcastIfOwner(saved, s)
            TodaySummaryWidget.requestRefresh(getApplication())
            showToast("Saved ${provider.displayName} ${if (direction == TxDirection.INCOMING) "received" else "sent"}")
        }
    }

    fun simulatePayment(
        amount: Double,
        walletId: String,
        partyName: String,
        direction: TxDirection = TxDirection.INCOMING
    ) {
        val provider = WalletRegistry.findById(walletId)
        viewModelScope.launch {
            val tx = PaymentTransaction(
                amount = amount,
                direction = direction.name,
                walletId = provider.id,
                walletName = provider.displayName,
                partyName = partyName.trim(),
                note = "Simulated test alert",
                rawText = "[SIMULATION] ${provider.displayName}: ${if (direction == TxDirection.INCOMING) "Received" else "Sent"} Rs. ${amount.toInt()} ${if (partyName.isNotBlank()) "from $partyName" else ""}",
                source = TxSource.SIMULATED.name,
                referenceId = "SIM${System.currentTimeMillis() % 100000}",
                announced = true
            )
            val id = repo.insertWithDedup(tx) ?: return@launch
            val saved = tx.copy(id = id)
            val s = settingsStore.settings.value
            voice.announceTransaction(saved, s, forceSpeak = true)
            linker.broadcastIfOwner(saved, s)
            TodaySummaryWidget.requestRefresh(getApplication())
        }
    }

    fun deleteTransaction(tx: PaymentTransaction) {
        viewModelScope.launch {
            repo.delete(tx)
            TodaySummaryWidget.requestRefresh(getApplication())
            showToast("Transaction deleted")
        }
    }

    fun clearSimulated() {
        viewModelScope.launch {
            val count = repo.deleteSimulated()
            TodaySummaryWidget.requestRefresh(getApplication())
            showToast("Cleared $count test alerts")
        }
    }

    fun exportPdf(periodLabel: String, transactions: List<PaymentTransaction>) {
        if (transactions.isEmpty()) {
            showToast("No transactions to export")
            return
        }
        val shopName = settingsStore.settings.value.shopName
        val result = PdfReportGenerator.exportAndShare(getApplication(), shopName, periodLabel, transactions)
        result.onFailure {
            showToast("PDF export failed: ${it.message}")
        }
    }

    fun setLinkRole(role: LinkRole, hostAddress: String? = null, pin: String? = null) {
        settingsStore.update { s ->
            s.copy(
                linkRole = role,
                linkHostAddress = hostAddress?.trim() ?: s.linkHostAddress,
                linkPin = pin?.trim()?.takeIf { it.isNotEmpty() } ?: s.linkPin
            )
        }
        linker.syncWithSettings(settingsStore.settings.value)
    }

    fun regenerateLinkPin() {
        settingsStore.regeneratePin()
        linker.syncWithSettings(settingsStore.settings.value)
    }

    fun getPairingPayload(): String = linker.buildPairingPayload(settingsStore.settings.value.linkPin)
    fun getLocalIp(): String = linker.getLocalIpAddress()

    fun completeOnboarding() {
        settingsStore.update { it.copy(onboardingCompleted = true) }
    }

    fun getAdminPin(): String = remoteConfigStore.getAdminPin()

    fun saveAdminPin(newPin: String) {
        remoteConfigStore.setAdminPin(newPin)
        showToast("Admin PIN updated")
    }

    fun saveRemoteConfigOverride(cfg: RemoteAppConfig) {
        remoteConfigStore.saveLocalOverride(cfg)
        showToast("Saved & applied across app!")
    }

    fun syncRemoteConfigFromGitHub() {
        remoteConfigStore.refreshFromRemoteAsync(ignoreLocalOverride = true)
        showToast("Checking GitHub for live config...")
    }

    fun resetRemoteConfigDefaults() {
        remoteConfigStore.resetToDefaults()
        showToast("Reset to Zahid Mobile Zone defaults")
    }

    fun exportRemoteConfigJson(): String = remoteConfigStore.exportJsonString()
}
