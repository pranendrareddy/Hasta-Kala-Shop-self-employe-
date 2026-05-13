package com.hastakalashop.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity): Long

    @Query("SELECT * FROM sales WHERE userId = :userId ORDER BY date DESC")
    fun getAllSales(userId: String): Flow<List<SaleEntity>>

    @Query("SELECT COUNT(*) FROM sales WHERE productName = :productName AND color = :color AND userId = :userId")
    suspend fun getSalesCount(productName: String, color: String, userId: String): Int

    @Update
    suspend fun updateSale(sale: SaleEntity): Int

    @Delete
    suspend fun deleteSale(sale: SaleEntity): Int

    @Query("SELECT * FROM sales WHERE id = :saleId")
    suspend fun getSaleById(saleId: Int): SaleEntity?

    @Query("SELECT SUM(price) FROM sales WHERE customerName = :customerName AND userId = :userId AND isPaid = 0")
    suspend fun getTotalDueForCustomer(customerName: String, userId: String): Int?

    @Query("SELECT SUM(price * quantity) FROM sales WHERE date BETWEEN :start AND :end")
    fun getIncome(start: Long, end: Long): Flow<Int?>

    @Query("SELECT SUM(quantity) FROM sales WHERE date BETWEEN :start AND :end")
    fun getTotalSales(start: Long, end: Long): Flow<Int?>

    @Query("""
        SELECT productName, SUM(quantity) as qty
        FROM sales
        GROUP BY productName
        ORDER BY qty DESC
    """)
    fun getBestSellers(): Flow<List<BestSeller>>
}

data class BestSeller(
    val productName: String,
    val qty: Int
)
