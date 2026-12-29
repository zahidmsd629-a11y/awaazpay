package com.awaazpay.soundbox.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.PaymentRepository
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.data.WalletRegistry
import com.awaazpay.soundbox.ui.components.SponsorAdCard
import com.awaazpay.soundbox.ui.components.SponsorCompactStrip
import com.awaazpay.soundbox.ui.components.TransactionRow
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.CardWhite
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.ExpenseRed
import com.awaazpay.soundbox.ui.theme.InkDark
import com.awaazpay.soundbox.ui.theme.InkMuted
import com.awaazpay.soundbox.util.Formatters

private enum class DateFilter(val label: String) {
    TODAY("Today"),
    WEEK("7 Days"),
    MONTH("30 Days"),
    ALL("All Time")
}

private enum class DirFilter(val label: String) {
    ALL("All"),
    IN("Received"),
    OUT("Sent")
}

@Composable
fun HisaabScreen(
    allTransactions: List<PaymentTransaction>,
    onOpenManualEntry: () -> Unit,
    onExportPdf: (periodLabel: String, list: List<PaymentTransaction>) -> Unit,
    onSelectTransaction: (PaymentTransaction) -> Unit
) {
    var dateFilter by remember { mutableStateOf(DateFilter.TODAY) }
    var dirFilter by remember { mutableStateOf(DirFilter.ALL) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(allTransactions, dateFilter, dirFilter, search) {
        val cutoff = when (dateFilter) {
            DateFilter.TODAY -> PaymentRepository.startOfTodayMillis()
            DateFilter.WEEK -> PaymentRepository.startOfDaysAgoMillis(6)
            DateFilter.MONTH -> PaymentRepository.startOfDaysAgoMillis(29)
            DateFilter.ALL -> 0L
        }
        val query = search.trim().lowercase()
        allTransactions.filter { tx ->
            val matchDate = tx.timestamp >= cutoff
            val matchDir = when (dirFilter) {
                DirFilter.ALL -> true
                DirFilter.IN -> tx.isIncoming
                DirFilter.OUT -> !tx.isIncoming
            }
            val matchSearch = query.isEmpty() ||
                tx.walletName.lowercase().contains(query) ||
                tx.partyName.lowercase().contains(query) ||
                tx.note.lowercase().contains(query) ||
                tx.amount.toInt().toString().contains(query)
            matchDate && matchDir && matchSearch
        }
    }

    val summary = remember(filtered) { PaymentRepository.summarize(filtered) }
    val breakdown = remember(filtered) { PaymentRepository.breakdownByWallet(filtered) }
    val maxVolume = remember(breakdown) {
        breakdown.maxOfOrNull { it.receivedTotal + it.sentTotal }?.coerceAtLeast(1.0) ?: 1.0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Daily Hisaab", style = MaterialTheme.typography.headlineMedium)
                    Text("${filtered.size} transactions • ${dateFilter.label}", style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onExportPdf(dateFilter.label, filtered) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = ExpenseRed)
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", color = InkDark, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onOpenManualEntry,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp)
                    }
                }
            }
        }

        // Date Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DateFilter.entries) { f ->
                    FilterChip(
                        selected = dateFilter == f,
                        onClick = { dateFilter = f },
                        label = { Text(f.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Summary KPI Card
        item {
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryCol("Received", Formatters.pkrCompact(summary.receivedTotal), "${summary.receivedCount} in", EmeraldPrimary)
                    SummaryCol("Sent", Formatters.pkrCompact(summary.sentTotal), "${summary.sentCount} out", ExpenseRed)
                    SummaryCol("Net Balance", Formatters.pkrCompact(summary.netTotal), "${summary.totalCount} total", InkDark)
                }
            }
        }

        // Search & Direction Filter
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search name, bank, or amount...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DirFilter.entries.forEach { d ->
                    FilterChip(
                        selected = dirFilter == d,
                        onClick = { dirFilter = d },
                        label = { Text(d.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSoft,
                            selectedLabelColor = EmeraldPrimary
                        )
                    )
                }
            }
        }

        // Wallet Breakdown Bars
        if (breakdown.isNotEmpty()) {
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Wallet-by-Wallet Breakdown", style = MaterialTheme.typography.titleMedium)
                        breakdown.forEach { item ->
                            val provider = WalletRegistry.findById(item.walletId)
                            val total = item.receivedTotal + item.sentTotal
                            val ratio = (total / maxVolume).toFloat().coerceIn(0.05f, 1f)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${item.walletName} (${item.count})", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        "+${Formatters.pkrCompact(item.receivedTotal)}" +
                                            if (item.sentTotal > 0) "  -${Formatters.pkrCompact(item.sentTotal)}" else "",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFEDF3EF))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(provider.color)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No transactions match this filter.",
                        modifier = Modifier.padding(24.dp),
                        color = InkMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                TransactionRow(tx = tx, onClick = { onSelectTransaction(tx) })
            }
        }

        item {
            if (com.awaazpay.soundbox.ui.components.LocalRemoteConfig.current.sponsor.showOnHisaab) {
                Spacer(Modifier.height(4.dp))
                SponsorAdCard(headline = "Free Hisaab Sponsored by")
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SummaryCol(label: String, value: String, sub: String, color: Color) {
    Column {
        Text(label, fontSize = 11.sp, color = InkMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(sub, fontSize = 11.sp, color = InkMuted)
    }
}
