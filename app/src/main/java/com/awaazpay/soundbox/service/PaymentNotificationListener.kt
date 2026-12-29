package com.awaazpay.soundbox.service

import android.app.Notification
import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.awaazpay.soundbox.AwaazPayApp
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.TxSource
import com.awaazpay.soundbox.parser.PaymentNotificationParser
import com.awaazpay.soundbox.widget.TodaySummaryWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PaymentNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        val settings = runCatching { AwaazPayApp.get().settingsStore.settings.value }.getOrNull()
        if (settings?.guardServiceEnabled == true && settings.soundboxEnabled) {
            PaymentGuardService.startIfPermitted(this)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        runCatching {
            requestRebind(ComponentName(this, PaymentNotificationListener::class.java))
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBar = sbn ?: return
        val pkg = statusBar.packageName ?: return
        if (pkg == packageName) return

        val notification = statusBar.notification ?: return
        // Skip ongoing status/foreground notifications (e.g., music players, active calls)
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val body = if (bigText.length > text.length) bigText else text
        if (title.isBlank() && body.isBlank()) return

        val parsed = PaymentNotificationParser.parse(pkg, title, body) ?: return

        scope.launch {
            val app = AwaazPayApp.get()
            val settings = app.settingsStore.settings.value

            // Respect user's selected bank/wallet toggles
            if (parsed.walletId !in settings.enabledWalletIds) return@launch

            val tx = PaymentTransaction(
                amount = parsed.amount,
                direction = parsed.direction.name,
                walletId = parsed.walletId,
                walletName = parsed.walletName,
                partyName = parsed.partyName,
                referenceId = parsed.referenceId,
                rawText = parsed.rawText,
                source = TxSource.NOTIFICATION.name,
                sourcePackage = pkg,
                timestamp = statusBar.postTime.takeIf { it > 0 } ?: System.currentTimeMillis(),
                announced = false
            )

            val insertedId = app.repository.insertWithDedup(tx) ?: return@launch
            val savedTx = tx.copy(id = insertedId)

            if (settings.soundboxEnabled) {
                app.voiceAnnouncer.announceTransaction(savedTx, settings)
                app.repository.markAnnounced(insertedId, true)
            }

            // Mirror alert to linked counter phone (if this phone is acting as Owner Host)
            app.counterLinkManager.broadcastIfOwner(savedTx, settings)

            // Refresh home screen widget immediately
            TodaySummaryWidget.requestRefresh(this@PaymentNotificationListener)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
