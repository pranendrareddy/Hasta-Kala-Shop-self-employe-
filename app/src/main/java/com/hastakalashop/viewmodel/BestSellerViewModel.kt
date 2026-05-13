package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hastakalashop.data.SaleDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await

data class ColorSalesCount(
    val colorName: String,
    val count: Int
)

data class ProductSalesCount(
    val productName: String,
    val count: Int,
    val rating: Float = 5.0f
)

data class DailySalesIncome(
    val dateStr: String,
    val income: Double
)

class BestSellerViewModel(private val saleDao: SaleDao) : ViewModel() {
    private val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    val salesByColor: StateFlow<List<ColorSalesCount>> = saleDao.getAllSales(userId)
        .map { sales ->
            sales.groupBy { it.color }
                .map { (color, list) ->
                    ColorSalesCount(color, list.size)
                }
                .sortedByDescending { it.count }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val salesByProduct: StateFlow<List<ProductSalesCount>> = saleDao.getAllSales(userId)
        .map { sales ->
            val salesCounts = sales.groupBy { it.productName }
                .mapValues { it.value.size }
            
            // Fetch all products from Firestore to ensure even 0-sale products show up
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            val allProducts = try {
                val snapshot = db.collection("products").get().await()
                snapshot.documents.associate { 
                    val name = it.getString("name") ?: ""
                    name to (it.getDouble("rating")?.toFloat() ?: 5.0f)
                }
            } catch (e: Exception) {
                emptyMap<String, Float>()
            }

            val combined = (allProducts.keys + salesCounts.keys).distinct().map { name ->
                ProductSalesCount(name, salesCounts[name] ?: 0, allProducts[name] ?: 5.0f)
            }.sortedByDescending { it.count }
            
            combined
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val dailySales: StateFlow<List<DailySalesIncome>> = saleDao.getAllSales(userId)
        .map { sales ->
            val sdf = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
            sales.groupBy { sdf.format(java.util.Date(it.date)) }
                .map { (dateStr, list) ->
                    DailySalesIncome(dateStr, list.sumOf { it.price.toDouble() })
                }
                .sortedBy { it.dateStr } // Naive sort, in production parse back to date
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}

class BestSellerViewModelFactory(private val saleDao: SaleDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BestSellerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BestSellerViewModel(saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
