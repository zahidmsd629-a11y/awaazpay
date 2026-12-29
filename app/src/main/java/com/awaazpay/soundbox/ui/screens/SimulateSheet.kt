package com.awaazpay.soundbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.TxDirection
import com.awaazpay.soundbox.data.WalletRegistry
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.InkMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulateSheet(
    onDismiss: () -> Unit,
    onSimulate: (amount: Double, walletId: String, party: String, direction: TxDirection) -> Unit
) {
    var walletId by remember { mutableStateOf("jazzcash") }
    var amountStr by remember { mutableStateOf("500") }
    var sender by remember { mutableStateOf("Ahmed Raza") }

    val presets = listOf("250", "500", "1500", "5000", "12500")
    val wallets = remember {
        listOf("jazzcash", "easypaisa", "sadapay", "nayapay", "meezan", "hbl", "raast")
            .map { WalletRegistry.findById(it) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Test Payment Soundbox", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Simulation only — koi asli paisa transfer nahi hota. Voice alert aur Hisaab foran test karein.",
                fontSize = 12.sp,
                color = InkMuted
            )

            Text("Wallet / Bank", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(wallets) { w ->
                    FilterChip(
                        selected = walletId == w.id,
                        onClick = { walletId = w.id },
                        label = { Text(w.displayName.substringBefore(" (")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = w.color,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text("Quick Amount (Rs.)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = amountStr == preset,
                        onClick = { amountStr = preset },
                        label = { Text(preset, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = amountStr,
                onValueChange = { if (it.all { ch -> ch.isDigit() }) amountStr = it },
                label = { Text("Custom Amount (Rs.)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sender,
                onValueChange = { sender = it },
                label = { Text("Sender Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 500.0
                    onSimulate(amt, walletId, sender, TxDirection.INCOMING)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Play Test Payment Alert", fontWeight = FontWeight.Bold)
            }
        }
    }
}
