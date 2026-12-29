package com.awaazpay.soundbox.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import kotlin.math.abs

class PaymentRepository(private val dao: PaymentDao) {

    val allTransactions: Flow<List<PaymentTransaction>> = dao.observeAll()

    fun observeSince(sinceMillis: Long): Flow<List<PaymentTransaction>> =
        dao.observeSince(sinceMillis)

    suspend fun getSinceSync(sinceMillis: Long): List<PaymentTransaction> =
        dao.getSinceSync(sinceMillis)

    suspend fun getById(id: Long): PaymentTransaction? = dao.getById(id)

    /**
     * Inserts a transaction while skipping near-duplicate alerts from the same wallet
     * (for instance when both the banking app notification and SMS arrive within 90 seconds).
     * Returns the inserted row ID, or null if skipped as a duplicate.
     */
    suspend fun insertWithDedup(
        tx: PaymentTransaction,
        dedupWindowMillis: Long = 90_000L
    ): Long? {
        val key = tx.dedupKey.ifBlank { buildDedupKey(tx.walletId, tx.direction, tx.amount, tx.referenceId) }
        val prepared = tx.copy(dedupKey = key)

        if (tx.txSource == TxSource.NOTIFICATION) {
            val duplicate = dao.findRecentDuplicate(key, tx.timestamp - dedupWindowMillis)
            if (duplicate != null) {
                return null
            }
        }
        return dao.insert(prepared)
    }

    suspend fun markAnnounced(id: Long, announced: Boolean = true) {
        dao.markAnnounced(id, announced)
    }

    suspend fun delete(tx: PaymentTransaction) {
        dao.delete(tx)
    }

    suspend fun deleteSimulated(): Int = dao.deleteSimulated()

    suspend fun deleteAll() = dao.deleteAll()

    companion object {
        fun buildDedupKey(
            walletId: String,
            direction: String,
            amount: Double,
            referenceId: String = ""
        ): String {
            val roundedAmount = (abs(amount) * 100).toLong()
            return if (referenceId.isNotBlank()) {
                "${walletId}_${direction}_${roundedAmount}_${referenceId.lowercase()}"
            } else {
                "${walletId}_${direction}_${roundedAmount}"
            }
        }

        fun startOfTodayMillis(): Long {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        fun startOfDaysAgoMillis(days: Int): Long {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -days)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        fun summarize(list: List<PaymentTransaction>): DailySummary {
            var rec = 0.0
            var sent = 0.0
            var recCount = 0
            var sentCount = 0
            for (tx in list) {
                if (tx.isIncoming) {
                    rec += tx.amount
                    recCount++
                } else {
                    sent += tx.amount
                    sentCount++
                }
            }
            return DailySummary(rec, sent, recCount, sentCount)
        }

        fun breakdownByWallet(list: List<PaymentTransaction>): List<WalletBreakdown> {
            return list.groupBy { it.walletId }
                .map { (walletId, items) ->
                    val name = items.firstOrNull()?.walletName ?: WalletRegistry.findById(walletId).displayName
                    var rec = 0.0
                    var sent = 0.0
                    for (item in items) {
                        if (item.isIncoming) rec += item.amount else sent += item.amount
                    }
                    WalletBreakdown(
                        walletId = walletId,
                        walletName = name,
                        receivedTotal = rec,
                        sentTotal = sent,
                        count = items.size
                    )
                }
                .sortedByDescending { it.receivedTotal + it.sentTotal }
        }
    }
}
