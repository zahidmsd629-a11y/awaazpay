package com.awaazpay.soundbox.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.BuildConfig
import com.awaazpay.soundbox.data.RemoteAppConfig
import com.awaazpay.soundbox.ui.components.AnnouncementBanner
import com.awaazpay.soundbox.ui.components.SponsorAdCard
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldDark
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.ExpenseRed
import com.awaazpay.soundbox.ui.theme.InkMuted

@Composable
fun AdminPanelScreen(
    config: RemoteAppConfig,
    syncStatus: String,
    isSyncing: Boolean,
    totalTxCount: Int,
    todayTxCount: Int,
    activeWalletsCount: Int,
    adminPin: String,
    onSaveConfig: (RemoteAppConfig) -> Unit,
    onSyncRemote: () -> Unit,
    onResetDefaults: () -> Unit,
    onChangePin: (String) -> Unit,
    onExportConfigJson: () -> String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = EmeraldPrimary)
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Admin Panel", style = MaterialTheme.typography.titleLarge)
                Text("Zahid Mobile Zone • Remote & Ad Control", fontSize = 11.5.sp, color = InkMuted)
            }
        }

        if (!unlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(EmeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                        }
                        Text("Enter Admin PIN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Default PIN: 0323 (aap andar ja kar PIN change kar sakte hain)",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                if (it.length <= 8 && it.all(Char::isDigit)) {
                                    pinInput = it
                                    pinError = false
                                }
                            },
                            label = { Text("Admin PIN") },
                            isError = pinError,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (pinError) {
                            Text("Galat PIN! Dobara try karein.", fontSize = 12.sp, color = ExpenseRed)
                        }
                        Button(
                            onClick = {
                                if (pinInput == adminPin) {
                                    unlocked = true
                                } else {
                                    pinError = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Unlock Admin Panel", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return
        }

        // Editable state hydrated from current config
        var spEnabled by remember(config) { mutableStateOf(config.sponsor.enabled) }
        var spName by remember(config) { mutableStateOf(config.sponsor.shopName) }
        var spLocation by remember(config) { mutableStateOf(config.sponsor.location) }
        var spPhone by remember(config) { mutableStateOf(config.sponsor.phoneDisplay) }
        var spWhatsapp by remember(config) { mutableStateOf(config.sponsor.whatsappE164) }
        var spTagline by remember(config) { mutableStateOf(config.sponsor.tagline) }
        var spHeadline by remember(config) { mutableStateOf(config.sponsor.headline) }

        var anEnabled by remember(config) { mutableStateOf(config.announcement.enabled) }
        var anType by remember(config) { mutableStateOf(config.announcement.type) }
        var anTitle by remember(config) { mutableStateOf(config.announcement.title) }
        var anMessage by remember(config) { mutableStateOf(config.announcement.message) }
        var anCtaLabel by remember(config) { mutableStateOf(config.announcement.ctaLabel) }
        var anCtaAction by remember(config) { mutableStateOf(config.announcement.ctaAction) }

        var newPin by remember { mutableStateOf("") }

        val previewConfig = config.copy(
            sponsor = config.sponsor.copy(
                enabled = spEnabled,
                shopName = spName,
                location = spLocation,
                phoneDisplay = spPhone,
                phoneRaw = spPhone.filter(Char::isDigit),
                whatsappE164 = spWhatsapp.filter(Char::isDigit),
                tagline = spTagline,
                headline = spHeadline
            ),
            announcement = config.announcement.copy(
                enabled = anEnabled,
                type = anType,
                title = anTitle,
                message = anMessage,
                ctaLabel = anCtaLabel,
                ctaAction = anCtaAction
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Analytics / Stats Overview
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Dashboard Overview", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStat("Today", "$todayTxCount")
                            MiniStat("Total Tx", "$totalTxCount")
                            MiniStat("Wallets", "$activeWalletsCount")
                            MiniStat("Version", "v${BuildConfig.VERSION_NAME}")
                        }
                        Text(syncStatus, fontSize = 11.5.sp, color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onSyncRemote,
                                enabled = !isSyncing,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (isSyncing) "Syncing..." else "Sync GitHub", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val json = onExportConfigJson()
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "AwaazPay app-config.json")
                                        putExtra(Intent.EXTRA_TEXT, json)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(share, "Share Config JSON")) }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Share JSON", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Live Preview
            item {
                Text("Live Preview", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnnouncementBanner(announcement = previewConfig.announcement, sponsor = previewConfig.sponsor)
                    SponsorAdCard(sponsor = previewConfig.sponsor)
                }
            }

            // Sponsor Ad Controls
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sponsor Advertising Control", style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = spEnabled,
                                onCheckedChange = { spEnabled = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                            )
                        }
                        OutlinedTextField(value = spName, onValueChange = { spName = it }, label = { Text("Shop Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = spLocation, onValueChange = { spLocation = it }, label = { Text("Location") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = spPhone, onValueChange = { spPhone = it }, label = { Text("Phone Display") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = spWhatsapp, onValueChange = { spWhatsapp = it }, label = { Text("WhatsApp (923XXXXXXXXX)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = spTagline, onValueChange = { spTagline = it }, label = { Text("Tagline") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = spHeadline, onValueChange = { spHeadline = it }, label = { Text("Badge Headline") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            // Broadcast Notice Controls
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Broadcast / Offer Banner", style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = anEnabled,
                                onCheckedChange = { anEnabled = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("promo" to "Promo", "info" to "Info", "urgent" to "Urgent").forEach { (k, label) ->
                                FilterChip(
                                    selected = anType == k,
                                    onClick = { anType = k },
                                    label = { Text(label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                        OutlinedTextField(value = anTitle, onValueChange = { anTitle = it }, label = { Text("Banner Title") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = anMessage, onValueChange = { anMessage = it }, label = { Text("Banner Message") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = anCtaLabel, onValueChange = { anCtaLabel = it }, label = { Text("Button Label") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("whatsapp" to "WhatsApp", "call" to "Call", "none" to "No Button").forEach { (k, label) ->
                                FilterChip(
                                    selected = anCtaAction == k,
                                    onClick = { anCtaAction = k },
                                    label = { Text(label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSoft,
                                        selectedLabelColor = EmeraldPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Save & Reset Actions
            item {
                Button(
                    onClick = { onSaveConfig(previewConfig) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save & Apply Changes", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onResetDefaults,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset to Zahid Mobile Zone Defaults")
                }
            }

            // Change Admin PIN
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Security • Change Admin PIN", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newPin,
                                onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) newPin = it },
                                label = { Text("New PIN (4+ digits)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onChangePin(newPin)
                                    newPin = ""
                                },
                                enabled = newPin.length >= 4,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Update")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldDark)
        Text(label, fontSize = 11.sp, color = InkMuted)
    }
}
