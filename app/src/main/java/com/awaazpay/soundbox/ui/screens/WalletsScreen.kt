package com.awaazpay.soundbox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.WalletRegistry
import com.awaazpay.soundbox.ui.components.SponsorCompactStrip
import com.awaazpay.soundbox.ui.components.WalletBadge
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.InkMuted

@Composable
fun WalletsScreen(
    enabledIds: Set<String>,
    onToggleWallet: (String) -> Unit,
    onSetAll: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val providers = WalletRegistry.selectableAlertProviders

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Banks & Wallets", style = MaterialTheme.typography.titleLarge)
                Text("${enabledIds.size} of ${providers.size} enabled", fontSize = 12.sp, color = InkMuted)
            }
            TextButton(onClick = { onSetAll(enabledIds.size < providers.size) }) {
                Text(
                    if (enabledIds.size < providers.size) "Enable All" else "Disable All",
                    color = EmeraldPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(providers, key = { it.id }) { provider ->
                val checked = provider.id in enabledIds
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalletBadge(provider.id)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(provider.displayName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("${provider.category} • ${provider.urduName}", fontSize = 12.sp, color = InkMuted)
                        }
                        Switch(
                            checked = checked,
                            onCheckedChange = { onToggleWallet(provider.id) },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                        )
                    }
                }
            }
            item {
                if (com.awaazpay.soundbox.ui.components.LocalRemoteConfig.current.sponsor.showOnWallets) {
                    SponsorCompactStrip()
                }
            }
        }
    }
}
