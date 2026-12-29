package com.awaazpay.soundbox.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<PaymentTransaction>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :sinceMillis ORDER BY timestamp DESC")
    fun observeSince(sinceMillis: Long): Flow<List<PaymentTransaction>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :sinceMillis ORDER BY timestamp DESC LIMIT 1")
    fun observeLatestSince(sinceMillis: Long): Flow<PaymentTransaction?>

    @Query("SELECT * FROM transactions WHERE timestamp >= :sinceMillis ORDER BY timestamp DESC")
    suspend fun getSinceSync(sinceMillis: Long): List<PaymentTransaction>

    @Query("SELECT * FROM transactions WHERE dedupKey = :dedupKey AND timestamp >= :minTimestamp LIMIT 1")
    suspend fun findRecentDuplicate(dedupKey: String, minTimestamp: Long): PaymentTransaction?

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PaymentTransaction?

    @Insert
    suspend fun insert(tx: PaymentTransaction): Long

    @Query("UPDATE transactions SET announced = :announced WHERE id = :id")
    suspend fun markAnnounced(id: Long, announced: Boolean)

    @Delete
    suspend fun delete(tx: PaymentTransaction)

    @Query("DELETE FROM transactions WHERE source = 'SIMULATED'")
    suspend fun deleteSimulated(): Int

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
