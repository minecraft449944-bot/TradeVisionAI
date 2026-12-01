package com.tradevision.ai.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TradeDao {

    @Query("SELECT * FROM trade_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TradeEntity>>

    @Query("SELECT * FROM trade_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TradeEntity?

    @Upsert
    suspend fun upsert(record: TradeEntity)

    @Query("UPDATE trade_records SET outcome = :outcome WHERE id = :id")
    suspend fun setOutcome(id: String, outcome: String?)

    @Query("DELETE FROM trade_records WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM trade_records")
    suspend fun clearAll()
}
