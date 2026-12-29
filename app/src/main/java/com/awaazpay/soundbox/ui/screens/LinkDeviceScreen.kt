package com.awaazpay.soundbox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.AppSettings
import com.awaazpay.soundbox.data.LinkRole
import com.awaazpay.soundbox.link.LinkStatus
import com.awaazpay.soundbox.link.QrCodeGenerator
import com.awaazpay.soundbox.ui.components.FreeForeverBanner
import com.awaazpay.soundbox.ui.components.SponsorAdCard
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldDark
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.InkDark
import com.awaazpay.soundbox.ui.theme.InkMuted

@Composable
fun LinkDeviceScreen(
    settings: AppSettings,
    status: LinkStatus,
    pairingPayload: String,
    localIp: String,
    onSelectRole: (role: LinkRole, hostIp: String?, pin: String?) -> Unit,
    onRegeneratePin: () -> Unit,
    onTestRelay: () -> Unit
) {
    var joinIp by remember(settings.linkHostAddress) { mutableStateOf(settings.linkHostAddress) }
    var joinPin by remember(settings.linkPin) { mutableStateOf(settings.linkPin) }

    val qrBitmap = remember(pairingPayload) { QrCodeGenerator.generate(pairingPayload, 460) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Counter Phone Link", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Dukaan ke doosre phone par payment ki awaaz sunayein — same Wi-Fi par bina internet server ke!",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Live status banner
        item {
            Surface(
                color = if (status.active) EmeraldSoft else CardWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (status.active) EmeraldPrimary.copy(alpha = 0.4f) else CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = if (status.active) EmeraldPrimary else InkMuted
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = status.role.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (status.active) EmeraldDark else InkDark
                        )
                        Text(status.message, fontSize = 12.sp, color = InkMuted)
                        if (status.lastSyncedEvent.isNotBlank()) {
                            Text(status.lastSyncedEvent, fontSize = 11.sp, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Role Selector Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinkRole.entries.forEach { role ->
                    FilterChip(
                        selected = settings.linkRole == role,
                        onClick = { onSelectRole(role, null, null) },
                        label = { Text(role.label.substringBefore(" ("), fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Owner Host Card with Real QR Code
        if (settings.linkRole == LinkRole.OWNER) {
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
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Owner Phone (Payment alerts yahan aate hain)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(14.dp))
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Pairing QR Code",
                                modifier = Modifier
                                    .size(210.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(6.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "IP: ${localIp.ifBlank { "Connect to Wi-Fi" }}   •   PIN: ${settings.linkPin}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = EmeraldDark
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Counter phone par AwaazPay kholein → Link → Counter → yeh IP aur PIN enter karein.",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = onRegeneratePin, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New PIN")
                            }
                            Button(
                                onClick = onTestRelay,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Send Test Alert")
                            }
                        }
                    }
                }
            }
        }

        // Counter Speaker Join Card
        if (settings.linkRole == LinkRole.COUNTER) {
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Devices, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Join Owner Phone", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        OutlinedTextField(
                            value = joinIp,
                            onValueChange = { joinIp = it },
                            label = { Text("Owner Phone IP (e.g. 192.168.1.5)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = joinPin,
                            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) joinPin = it },
                            label = { Text("4-digit Pairing PIN") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSelectRole(LinkRole.COUNTER, joinIp, joinPin) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Connect Counter Speaker", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (settings.linkRole == LinkRole.OFF) {
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "How it works:\n1. Both phones connect to the same shop Wi-Fi or mobile hotspot.\n2. Owner phone selects \"Owner Phone\" to show its QR, IP & PIN.\n3. Staff counter phone selects \"Counter Phone\" and enters the IP & PIN.\n4. Every incoming payment alert speaks on BOTH phones within ~1.5 seconds!",
                            fontSize = 13.sp,
                            color = InkMuted,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        item {
            FreeForeverBanner()
        }

        item {
            if (com.awaazpay.soundbox.ui.components.LocalRemoteConfig.current.sponsor.showOnLink) {
                SponsorAdCard(headline = "Counter Link Free • Sponsored by")
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
