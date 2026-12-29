package com.awaazpay.soundbox.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.awaazpay.soundbox.AwaazPayApp

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val settings = runCatching { AwaazPayApp.get().settingsStore.settings.value }.getOrNull()
            if (settings?.guardServiceEnabled == true && settings.soundboxEnabled) {
                PaymentGuardService.startIfPermitted(context)
            }
        }
    }
}
