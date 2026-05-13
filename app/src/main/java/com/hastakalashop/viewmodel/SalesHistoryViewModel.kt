package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hastakalashop.data.SaleDao
import com.hastakalashop.data.SaleEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class DateFilter(val displayName: String) {
    ALL_TIME("All Time"),
    TODAY("Today"),
    LAST_7_DAYS("Last 7 Days"),
    LAST_30_DAYS("Last 30 Days")
}

class SalesHistoryViewModel(private val saleDao: SaleDao) : ViewModel() {

    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _dateFilter = MutableStateFlow(DateFilter.ALL_TIME)
    val dateFilter: StateFlow<DateFilter> = _dateFilter

    private val rawSales = if (userId.isNotEmpty()) {
        saleDao.getAllSales(userId)
    } else {
        emptyFlow()
    }

    val filteredSales: StateFlow<List<SaleEntity>> = combine(
        rawSales,
        _searchQuery,
        _dateFilter
    ) { sales, query, filter ->
        sales.filter { sale ->
            val matchesQuery = if (query.isBlank()) true else sale.productName.contains(query, ignoreCase = true)
            val matchesDate = when (filter) {
                DateFilter.ALL_TIME -> true
                DateFilter.TODAY -> isToday(sale.date)
                DateFilter.LAST_7_DAYS -> isWithinDays(sale.date, 7)
                DateFilter.LAST_30_DAYS -> isWithinDays(sale.date, 30)
            }
            matchesQuery && matchesDate
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateDateFilter(filter: DateFilter) {
        _dateFilter.value = filter
    }

    private fun isToday(dateInMillis: Long): Boolean {
        val calendar = Calendar.getInstance()
        val todayStart = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return dateInMillis >= todayStart
    }

    private fun isWithinDays(dateInMillis: Long, days: Int): Boolean {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        val limit = calendar.timeInMillis
        return dateInMillis >= limit
    }

    fun deleteSale(sale: SaleEntity) {
        viewModelScope.launch {
            saleDao.deleteSale(sale)
            if (sale.userId.isNotEmpty()) {
                FirebaseFirestore.getInstance()
                    .collection("users").document(sale.userId).collection("sales")
                    .document(sale.id.toString())
                    .delete()
            }
        }
    }

    fun updateSale(sale: SaleEntity) {
        viewModelScope.launch {
            saleDao.updateSale(sale)
            if (sale.userId.isNotEmpty()) {
                FirebaseFirestore.getInstance()
                    .collection("users").document(sale.userId).collection("sales")
                    .document(sale.id.toString())
                    .set(sale)
            }
        }
    }
}

class SalesHistoryViewModelFactory(private val saleDao: SaleDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalesHistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SalesHistoryViewModel(saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
