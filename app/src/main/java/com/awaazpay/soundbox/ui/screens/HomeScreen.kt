package com.awaazpay.soundbox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.BuildConfig
import com.awaazpay.soundbox.data.AppSettings
import com.awaazpay.soundbox.data.DailySummary
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.WalletBreakdown
import com.awaazpay.soundbox.ui.components.AnnouncementBanner
import com.awaazpay.soundbox.ui.components.FreeForeverBanner
import com.awaazpay.soundbox.ui.components.SponsorAdCard
import com.awaazpay.soundbox.ui.components.SponsorCompactStrip
import com.awaazpay.soundbox.ui.components.StatusDot
import com.awaazpay.soundbox.ui.components.TransactionRow
import com.awaazpay.soundbox.ui.components.UpdateAvailableBanner
import com.awaazpay.soundbox.ui.components.WalletBadge
import com.awaazpay.soundbox.ui.state.PermissionHealth
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldDark
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.GoldAccent
import com.awaazpay.soundbox.ui.theme.GoldSoft
import com.awaazpay.soundbox.ui.theme.InkDark
import com.awaazpay.soundbox.ui.theme.InkMuted
import com.awaazpay.soundbox.util.Formatters

@Composable
fun HomeScreen(
    settings: AppSettings,
    summary: DailySummary,
    breakdown: List<WalletBreakdown>,
    recentTransactions: List<PaymentTransaction>,
    permissions: PermissionHealth,
    isSpeaking: Boolean,
    onToggleSoundbox: (Boolean) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onOpenSimulate: () -> Unit,
    onOpenManualEntry: () -> Unit,
    onTestVoice: () -> Unit,
    onExportPdf: () -> Unit,
    onViewAllHistory: () -> Unit,
    onOpenWallets: () -> Unit,
    onSelectTransaction: (PaymentTransaction) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = settings.shopName.ifBlank { "AwaazPay Soundbox" },
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = Formatters.dayHeader(System.currentTimeMillis()),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Surface(
                    color = if (isSpeaking) GoldSoft else EmeraldSoft,
                    shape = CircleShape,
                    modifier = Modifier.clickable(onClick = onTestVoice)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (settings.soundboxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Test Voice",
                            tint = if (isSpeaking) Color(0xFF9A6D00) else EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isSpeaking) "Speaking" else settings.voiceLanguage.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSpeaking) Color(0xFF9A6D00) else EmeraldDark
                        )
                    }
                }
            }
        }

        // Hero Soundbox & Today's Total Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(EmeraldPrimary, EmeraldDark))
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusDot(
                            active = settings.soundboxEnabled && permissions.notificationListenerEnabled,
                            label = when {
                                !settings.soundboxEnabled -> "Soundbox Paused"
                                !permissions.notificationListenerEnabled -> "Needs Permission"
                                else -> "Listening Live"
                            }
                        )
                        Switch(
                            checked = settings.soundboxEnabled,
                            onCheckedChange = onToggleSoundbox,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = EmeraldDark,
                                checkedTrackColor = GoldAccent,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0x55FFFFFF)
                            )
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Today's Received",
                        color = Color(0xFFD4F2E7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Formatters.pkr(summary.receivedTotal),
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x1FFFFFFF))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroMetric("Incoming", "${summary.receivedCount} alerts", Color.White)
                        HeroMetric("Sent Out", Formatters.pkrCompact(summary.sentTotal), Color(0xFFFFD5D5))
                        HeroMetric("Net", Formatters.pkrCompact(summary.netTotal), GoldAccent)
                    }
                }
            }
        }

        // 100% Free A-to-Z Banner + Live Broadcast Notice + Sponsor Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FreeForeverBanner()
                UpdateAvailableBanner(currentVersionCode = BuildConfig.VERSION_CODE)
                AnnouncementBanner()
                if (com.awaazpay.soundbox.ui.components.LocalRemoteConfig.current.sponsor.showOnHome) {
                    SponsorCompactStrip()
                }
            }
        }

        // Setup Health Warning Card (only when permission needed)
        if (!permissions.notificationListenerEnabled) {
            item {
                Surface(
                    color = GoldSoft,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = Color(0xFF8A6500),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Step 1: Notification Access chahiye",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF5D4300)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "JazzCash, Easypaisa aur bank alerts sunne ke liye Notification Access ON karein. Koi PIN ya OTP nahi chahiye.",
                            fontSize = 12.sp,
                            color = Color(0xFF6B520F)
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onOpenNotificationAccess,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Enable Notification Access")
                        }
                    }
                }
            }
        } else if (!permissions.ignoringBatteryOptimizations) {
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRequestBatteryExemption)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldPrimary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Keep Soundbox Alive (Payment Guard)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Tap to set Battery to Unrestricted on Android 14/15+", fontSize = 11.sp, color = InkMuted)
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard("Test Alert", Icons.Rounded.Bolt, EmeraldPrimary, onOpenSimulate, Modifier.weight(1f))
                QuickActionCard("Add Manual", Icons.Rounded.Add, Color(0xFF0067B1), onOpenManualEntry, Modifier.weight(1f))
                QuickActionCard("Voice Test", Icons.Rounded.VolumeUp, Color(0xFF8A6500), onTestVoice, Modifier.weight(1f))
                QuickActionCard("PDF Report", Icons.Rounded.PictureAsPdf, Color(0xFFB71C1C), onExportPdf, Modifier.weight(1f))
            }
        }

        // Active Wallets Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today by Wallet / Bank", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onOpenWallets) {
                    Text("${settings.enabledWalletIds.size} active", color = EmeraldPrimary, fontSize = 12.sp)
                }
            }
            if (breakdown.isEmpty()) {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Ready for JazzCash, Easypaisa, SadaPay, NayaPay & 14 Pakistani banks.",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(breakdown, key = { it.walletId }) { item ->
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WalletBadge(item.walletId, size = 34.dp)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(item.walletName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                                    Text(Formatters.pkr(item.receivedTotal), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Alerts Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Payments", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onViewAllHistory) {
                    Text("See All", color = EmeraldPrimary)
                }
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(EmeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Abhi koi payment alert nahi aaya", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Neeche Test Alert daba kar foran Urdu/English voice alert aur Hisaab try karein!",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onOpenSimulate,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Simulate Rs. 500 Alert")
                        }
                    }
                }
            }
        } else {
            items(recentTransactions.take(8), key = { it.id }) { tx ->
                TransactionRow(tx = tx, onClick = { onSelectTransaction(tx) })
            }
        }

        item {
            if (com.awaazpay.soundbox.ui.components.LocalRemoteConfig.current.sponsor.showOnHome) {
                SponsorAdCard(headline = "Powered & Sponsored by")
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, valueColor: Color) {
    Column {
        Text(label, color = Color(0xFFD4F2E7), fontSize = 11.sp)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = CardWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkDark,
                maxLines = 1
            )
        }
    }
}
