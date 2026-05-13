package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hastakalashop.data.SaleDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class StockAlertItem(
    val productName: String,
    val color: String,
    val remainingStock: Int
)

class StockAlertViewModel(private val saleDao: SaleDao) : ViewModel() {
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val lowStockItems: StateFlow<List<StockAlertItem>> = saleDao.getAllSales(userId)
        .map { sales ->
            val grouped = sales.groupBy { Pair(it.productName, it.color) }
            val alerts = mutableListOf<StockAlertItem>()
            
            // Assume starting stock is 10 for any sold product+color combination
            grouped.forEach { (productColorPair, list) ->
                val salesCount = list.size
                val remaining = 10 - salesCount
                if (remaining <= 2) {
                    alerts.add(StockAlertItem(productColorPair.first, productColorPair.second, remaining))
                }
            }
            
            alerts.sortedBy { it.remainingStock }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}

class StockAlertViewModelFactory(private val saleDao: SaleDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StockAlertViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StockAlertViewModel(saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
