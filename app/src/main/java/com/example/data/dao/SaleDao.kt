package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.SaleItemEntity
import com.example.data.model.SaleTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Query("SELECT * FROM sale_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<SaleTransactionEntity>>

    @Query("SELECT * FROM sale_transactions WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getTransactionsBetween(startTime: Long, endTime: Long): Flow<List<SaleTransactionEntity>>

    @Query("SELECT * FROM sale_transactions WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    suspend fun getTransactionsBetweenSync(startTime: Long, endTime: Long): List<SaleTransactionEntity>

    @Query("SELECT * FROM sale_transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): SaleTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: SaleTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    @Query("SELECT * FROM sale_items WHERE transactionId = :transactionId")
    fun getItemsForTransaction(transactionId: Long): Flow<List<SaleItemEntity>>

    @Query("SELECT * FROM sale_items WHERE transactionId = :transactionId")
    suspend fun getItemsForTransactionSync(transactionId: Long): List<SaleItemEntity>

    @Query("SELECT * FROM sale_items WHERE timestamp >= :startTime AND timestamp <= :endTime")
    fun getItemsBetween(startTime: Long, endTime: Long): Flow<List<SaleItemEntity>>

    @Query("SELECT * FROM sale_items WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getItemsBetweenSync(startTime: Long, endTime: Long): List<SaleItemEntity>

    @Query("SELECT * FROM sale_items ORDER BY timestamp DESC")
    fun getAllSaleItems(): Flow<List<SaleItemEntity>>

    @Query("SELECT COUNT(*) FROM sale_transactions")
    suspend fun countTransactions(): Int
}
