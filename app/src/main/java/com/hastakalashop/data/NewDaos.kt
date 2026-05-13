package com.hastakalashop.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun getAllCartItems(): Flow<List<CartEntity>>

    @Query("SELECT * FROM cart_items")
    suspend fun getAllCartItemsOnce(): List<CartEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(item: CartEntity): Long

    @Update
    suspend fun updateCartItem(item: CartEntity): Int

    @Delete
    suspend fun removeFromCart(item: CartEntity): Int

    @Query("DELETE FROM cart_items")
    suspend fun clearCart(): Int

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND color = :color LIMIT 1")
    suspend fun getCartItem(productId: String, color: String): CartEntity?
}

@Dao
interface PayoutDao {
    @Query("SELECT * FROM payouts WHERE workerId = :workerId ORDER BY date DESC")
    fun getPayoutsForWorker(workerId: Int): Flow<List<PayoutEntity>>

    @Insert
    suspend fun addPayout(payout: PayoutEntity): Long
}
