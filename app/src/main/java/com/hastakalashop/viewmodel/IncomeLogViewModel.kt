package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hastakalashop.data.SaleDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyIncome(
    val dateStr: String,
    val income: Int,
    val timestamp: Long
)

class IncomeLogViewModel(private val saleDao: SaleDao) : ViewModel() {
    private val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    private val _selectedFilter = MutableStateFlow("Last 7 Days")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()
    
    val totalIncome: StateFlow<Int> = combine(
        saleDao.getAllSales(userId),
        _selectedFilter
    ) { sales, filter ->
        val currentTime = System.currentTimeMillis()
        val durationMillis = if (filter == "Last 7 Days") {
            7L * 24 * 60 * 60 * 1000 // 7 days
        } else {
            30L * 24 * 60 * 60 * 1000 // 30 days
        }
        
        sales.filter { sale -> 
            (currentTime - sale.date) <= durationMillis 
        }.sumOf { it.price }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )
    val incomeTrend: StateFlow<List<DailyIncome>> = combine(
        saleDao.getAllSales(userId),
        _selectedFilter
    ) { sales, filter ->
        val currentTime = System.currentTimeMillis()
        val durationMillis = if (filter == "Last 7 Days") {
            7L * 24 * 60 * 60 * 1000 // 7 days
        } else {
            30L * 24 * 60 * 60 * 1000 // 30 days
        }
        
        val filteredSales = sales.filter { sale -> 
            (currentTime - sale.date) <= durationMillis 
        }

        val format = SimpleDateFormat("MMM dd", Locale.getDefault())
        
        filteredSales.groupBy { format.format(Date(it.date)) }
            .map { (dateStr, salesForDay) ->
                val dayIncome = salesForDay.sumOf { it.price }
                val maxTimestamp = salesForDay.maxOf { it.date }
                DailyIncome(dateStr, dayIncome, maxTimestamp)
            }
            .sortedBy { it.timestamp }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }
}

class IncomeLogViewModelFactory(private val saleDao: SaleDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IncomeLogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IncomeLogViewModel(saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
