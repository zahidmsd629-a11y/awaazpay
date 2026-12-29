package com.awaazpay.soundbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.TxDirection
import com.awaazpay.soundbox.data.WalletRegistry
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.ExpenseRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntrySheet(
    onDismiss: () -> Unit,
    onSave: (amount: Double, direction: TxDirection, walletId: String, party: String, note: String, announce: Boolean) -> Unit
) {
    var direction by remember { mutableStateOf(TxDirection.INCOMING) }
    var amountStr by remember { mutableStateOf("") }
    var selectedWallet by remember { mutableStateOf("cash") }
    var party by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var announce by remember { mutableStateOf(true) }

    val quickWallets = remember {
        listOf("cash", "easypaisa", "jazzcash", "sadapay", "nayapay", "meezan", "hbl", "ubl")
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
            Text("Manual Hisaab Entry", style = MaterialTheme.typography.headlineMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = direction == TxDirection.INCOMING,
                    onClick = { direction = TxDirection.INCOMING },
                    label = { Text("Payment Received (IN)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = direction == TxDirection.OUTGOING,
                    onClick = { direction = TxDirection.OUTGOING },
                    label = { Text("Paid Out (OUT)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ExpenseRed,
                        selectedLabelColor = Color.White
                    )
                )
            }

            OutlinedTextField(
                value = amountStr,
                onValueChange = { input ->
                    if (input.all { it.isDigit() || it == '.' }) amountStr = input
                },
                label = { Text("Amount (Rs.)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Text("Method / Wallet", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickWallets) { w ->
                        FilterChip(
                            selected = selectedWallet == w.id,
                            onClick = { selectedWallet = w.id },
                            label = { Text(w.displayName.substringBefore(" (")) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = w.color,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = party,
                onValueChange = { party = it },
                label = { Text("Customer / Supplier Name (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Speak aloud on save", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Switch(
                    checked = announce,
                    onCheckedChange = { announce = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                )
            }

            Button(
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    onSave(amount, direction, selectedWallet, party, note, announce)
                    onDismiss()
                },
                enabled = (amountStr.toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save to Hisaab", fontWeight = FontWeight.Bold)
            }
        }
    }
}
