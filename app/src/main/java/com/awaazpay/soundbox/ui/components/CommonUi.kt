package com.awaazpay.soundbox.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.TxSource
import com.awaazpay.soundbox.data.WalletRegistry
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.ExpenseRed
import com.awaazpay.soundbox.ui.theme.ExpenseSoft
import com.awaazpay.soundbox.ui.theme.GoldAccent
import com.awaazpay.soundbox.ui.theme.GoldSoft
import com.awaazpay.soundbox.ui.theme.InkDark
import com.awaazpay.soundbox.ui.theme.InkMuted
import com.awaazpay.soundbox.util.Formatters

@Composable
fun WalletBadge(walletId: String, size: Dp = 42.dp) {
    val provider = WalletRegistry.findById(walletId)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(provider.color.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = provider.shortName,
            color = provider.color,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (provider.shortName.length >= 3) 11.sp else 13.sp
        )
    }
}

@Composable
fun TransactionRow(
    tx: PaymentTransaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = CardWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WalletBadge(tx.walletId)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tx.partyName.ifBlank { tx.walletName },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (tx.txSource == TxSource.SIMULATED) {
                        Spacer(Modifier.width(6.dp))
                        SourceChip("TEST", GoldSoft, Color(0xFF8A6500))
                    } else if (tx.txSource == TxSource.MANUAL) {
                        Spacer(Modifier.width(6.dp))
                        SourceChip("MANUAL", EmeraldSoft, EmeraldPrimary)
                    } else if (tx.txSource == TxSource.COUNTER_LINK) {
                        Spacer(Modifier.width(6.dp))
                        SourceChip("SYNC", Color(0xFFE3F2FD), Color(0xFF1565C0))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${tx.walletName} • ${Formatters.relativeTime(tx.timestamp)}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (tx.isIncoming) "+" else "-") + Formatters.pkr(tx.amount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (tx.isIncoming) EmeraldPrimary else ExpenseRed
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (tx.isIncoming) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (tx.isIncoming) EmeraldPrimary else ExpenseRed
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = if (tx.isIncoming) "Received" else "Sent",
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
            }
        }
    }
}

@Composable
fun SourceChip(label: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = label, color = fg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatusDot(active: Boolean, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (active) Color(0x33FFFFFF) else Color(0x33000000))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) GoldAccent else Color(0xFFB0BEC5))
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    tx: PaymentTransaction,
    onDismiss: () -> Unit,
    onReplayVoice: () -> Unit,
    onDelete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WalletBadge(tx.walletId, size = 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(tx.walletName, style = MaterialTheme.typography.titleLarge)
                    Text(Formatters.fullDateTime(tx.timestamp), style = MaterialTheme.typography.bodyMedium)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (tx.isIncoming) EmeraldSoft else ExpenseSoft)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (tx.isIncoming) "RECEIVED" else "SENT",
                        color = if (tx.isIncoming) EmeraldPrimary else ExpenseRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = Formatters.pkr(tx.amount),
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (tx.isIncoming) EmeraldPrimary else ExpenseRed
            )
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(Modifier.height(12.dp))

            DetailRow("Sender / Party", tx.partyName.ifBlank { "Not included in alert" })
            if (tx.referenceId.isNotBlank()) DetailRow("Reference / TID", tx.referenceId)
            DetailRow("Source", tx.txSource.name.replace("_", " "))
            if (tx.note.isNotBlank()) DetailRow("Note", tx.note)
            if (tx.rawText.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFF3F6F4),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Original Notification Text", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InkMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(tx.rawText, fontSize = 12.sp, color = InkDark)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onReplayVoice,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Replay Alert")
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ExpenseRed),
                    border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.4f))
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Delete")
                }
            }
            Spacer(Modifier.height(14.dp))
            SponsorMiniFooter()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = InkMuted)
        Spacer(Modifier.width(12.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
    }
}
