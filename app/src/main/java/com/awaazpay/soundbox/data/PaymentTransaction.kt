package com.awaazpay.soundbox.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TxDirection {
    INCOMING,
    OUTGOING
}

enum class TxSource {
    NOTIFICATION,
    MANUAL,
    SIMULATED,
    COUNTER_LINK
}

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["walletId"]),
        Index(value = ["dedupKey"])
    ]
)
data class PaymentTransaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val direction: String = TxDirection.INCOMING.name,
    val walletId: String,
    val walletName: String,
    val partyName: String = "",
    val referenceId: String = "",
    val note: String = "",
    val rawText: String = "",
    val source: String = TxSource.NOTIFICATION.name,
    val sourcePackage: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val dedupKey: String = "",
    val announced: Boolean = false
) {
    val isIncoming: Boolean get() = direction == TxDirection.INCOMING.name
    val txSource: TxSource get() = runCatching { TxSource.valueOf(source) }.getOrDefault(TxSource.NOTIFICATION)
}

data class DailySummary(
    val receivedTotal: Double = 0.0,
    val sentTotal: Double = 0.0,
    val receivedCount: Int = 0,
    val sentCount: Int = 0
) {
    val netTotal: Double get() = receivedTotal - sentTotal
    val totalCount: Int get() = receivedCount + sentCount
}

data class WalletBreakdown(
    val walletId: String,
    val walletName: String,
    val receivedTotal: Double,
    val sentTotal: Double,
    val count: Int
)
