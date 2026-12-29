package com.awaazpay.soundbox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.AppSettings
import com.awaazpay.soundbox.data.VoiceLanguage
import com.awaazpay.soundbox.ui.components.FreeForeverBanner
import com.awaazpay.soundbox.ui.components.SponsorAdCard
import com.awaazpay.soundbox.ui.state.PermissionHealth
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.ExpenseRed
import com.awaazpay.soundbox.ui.theme.GoldAccent
import com.awaazpay.soundbox.ui.theme.GoldSoft
import com.awaazpay.soundbox.ui.theme.InkMuted

@Composable
fun SettingsScreen(
    settings: AppSettings,
    permissions: PermissionHealth,
    urduVoiceAvailable: Boolean,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onToggleGuardService: (Boolean) -> Unit,
    onSetLanguage: (VoiceLanguage) -> Unit,
    onTestVoice: () -> Unit,
    onInstallUrduVoice: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onExportPdf: () -> Unit,
    onClearSimulated: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
        }

        item {
            FreeForeverBanner()
        }

        item {
            if (com.awaazpay.soundbox.ui.components.LocalRemoteConfig.current.sponsor.showOnSettings) {
                SponsorAdCard(headline = "Official Sponsor")
            }
        }

        // Voice Language & Soundbox Settings
        item {
            SettingsCard(title = "Voice Soundbox") {
                Text("Announcement Language", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VoiceLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = settings.voiceLanguage == lang,
                            onClick = { onSetLanguage(lang) },
                            label = { Text(lang.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (settings.voiceLanguage == VoiceLanguage.URDU && !urduVoiceAvailable) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Phone mein Urdu TTS voice pack install nahi hai (abhi Roman Urdu fallback chal raha hai).",
                                fontSize = 12.sp,
                                color = Color(0xFF5D4300)
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(onClick = onInstallUrduVoice, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Install Urdu Voice Data", fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = settings.shopName,
                    onValueChange = { name -> onUpdateSettings { it.copy(shopName = name) } },
                    label = { Text("Shop Name (spoken in alerts & PDF)") },
                    placeholder = { Text("e.g. Zahid Mobile Zone") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))
                ToggleRow("Soundbox Chime before voice", settings.chimeEnabled) { v -> onUpdateSettings { it.copy(chimeEnabled = v) } }
                ToggleRow("Volume Boost (loud counter mode)", settings.volumeBoost) { v -> onUpdateSettings { it.copy(volumeBoost = v) } }
                ToggleRow("Speak Shop Name prefix", settings.speakShopName) { v -> onUpdateSettings { it.copy(speakShopName = v) } }
                ToggleRow("Speak Sender / Receiver name", settings.speakSenderName) { v -> onUpdateSettings { it.copy(speakSenderName = v) } }
                ToggleRow("Speak Wallet / Bank name", settings.speakWalletName) { v -> onUpdateSettings { it.copy(speakWalletName = v) } }
                ToggleRow("Announce Outgoing (sent) payments", settings.announceOutgoing) { v -> onUpdateSettings { it.copy(announceOutgoing = v) } }
                ToggleRow("Quiet Hours (11 PM – 7 AM)", settings.quietHoursEnabled) { v -> onUpdateSettings { it.copy(quietHoursEnabled = v) } }

                Spacer(Modifier.height(8.dp))
                Text("Voice Speed: ${String.format("%.2fx", settings.speechRate)}", fontSize = 12.sp, color = InkMuted)
                Slider(
                    value = settings.speechRate,
                    onValueChange = { v -> onUpdateSettings { it.copy(speechRate = v) } },
                    valueRange = 0.75f..1.35f,
                    colors = SliderDefaults.colors(thumbColor = EmeraldPrimary, activeTrackColor = EmeraldPrimary)
                )

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onTestVoice,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Voice Alert (Rs. 1,500)")
                }
            }
        }

        // Banks & Wallets Selector
        item {
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenWallets)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Banks & Wallets", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("${settings.enabledWalletIds.size} providers active for voice alerts", fontSize = 12.sp, color = InkMuted)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkMuted)
                }
            }
        }

        // Admin Panel Entry (PIN Protected)
        item {
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAdminPanel)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = Color(0xFF8A6500))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Admin Panel (Zahid Mobile Zone)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Manage sponsor ads, promo banner & live GitHub sync", fontSize = 12.sp, color = InkMuted)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkMuted)
                }
            }
        }

        // Payment Guard & Permissions
        item {
            SettingsCard(title = "Payment Guard & Permissions") {
                ToggleRow("Payment Guard Foreground Service", settings.guardServiceEnabled, onToggleGuardService)
                HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                ActionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Notification Access",
                    subtitle = if (permissions.notificationListenerEnabled) "Enabled • Listening" else "Tap to enable (Required)",
                    statusColor = if (permissions.notificationListenerEnabled) EmeraldPrimary else ExpenseRed,
                    onClick = onOpenNotificationAccess
                )
                Spacer(Modifier.height(10.dp))
                ActionRow(
                    icon = Icons.Rounded.Shield,
                    title = "Battery Optimization",
                    subtitle = if (permissions.ignoringBatteryOptimizations) "Unrestricted • Safe" else "Tap to disable battery kill",
                    statusColor = if (permissions.ignoringBatteryOptimizations) EmeraldPrimary else Color(0xFF9A6D00),
                    onClick = onRequestBatteryExemption
                )
            }
        }

        // Data & Reports
        item {
            SettingsCard(title = "Reports & Data") {
                ActionRow(
                    icon = Icons.Rounded.PictureAsPdf,
                    title = "Export Full PDF Hisaab",
                    subtitle = "Share ledger via WhatsApp or save PDF",
                    statusColor = EmeraldPrimary,
                    onClick = onExportPdf
                )
                Spacer(Modifier.height(10.dp))
                ActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "Clear Test / Simulated Alerts",
                    subtitle = "Keep real bank & manual entries safe",
                    statusColor = InkMuted,
                    onClick = onClearSimulated
                )
            }
        }

        // Privacy & Disclaimer
        item {
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Privacy & Safety", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "AwaazPay never asks for bank account numbers, passwords, PIN, or OTP. All notifications and Hisaab data stay locally on your phone (offline-first). Voice alerts are not final proof of settlement — verify large amounts inside your official bank/wallet app.\n\nIndependent utility app (v1.0.0) — not affiliated with JazzCash, Easypaisa, or any bank.",
                            fontSize = 11.5.sp,
                            color = InkMuted,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
        )
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    statusColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 12.sp, color = statusColor)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkMuted)
    }
}
