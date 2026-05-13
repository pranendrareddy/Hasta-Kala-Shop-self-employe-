package com.hastakalashop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productName: String,
    val price: Int,
    val quantity: Int = 1,
    val date: Long = System.currentTimeMillis(),
    val color: String = "",
    val customerName: String = "",
    val userId: String = "",
    val profit: Int = 0,
    val isPaid: Boolean = true,
    val originalPrice: Int = 0,
    val discount: Int = 0,
    val taxAmount: Int = 0,
    val workerName: String = ""
)
