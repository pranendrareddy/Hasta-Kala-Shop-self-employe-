package com.hastakalashop.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockHistory(stockHistory: StockHistoryEntity): Long

    @Query("SELECT * FROM stock_history WHERE userId = :userId ORDER BY date DESC")
    fun getAllStockHistory(userId: String): Flow<List<StockHistoryEntity>>

    @Query("SELECT SUM(quantityChange) FROM stock_history WHERE productName = :productName AND color = :color AND userId = :userId")
    suspend fun getTotalAddedStock(productName: String, color: String, userId: String): Int
}
