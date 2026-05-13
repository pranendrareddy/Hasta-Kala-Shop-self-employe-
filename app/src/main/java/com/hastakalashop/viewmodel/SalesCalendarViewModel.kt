package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hastakalashop.data.SaleDao
import com.hastakalashop.data.SaleEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SalesCalendarState(
    val salesByDate: Map<String, List<SaleEntity>> = emptyMap(),
    val selectedDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val selectedDateSales: List<SaleEntity> = emptyList()
)

class SalesCalendarViewModel(private val saleDao: SaleDao) : ViewModel() {
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    private val _selectedDate = MutableStateFlow(dateFormat.format(Date()))

    val state: StateFlow<SalesCalendarState> = combine(
        saleDao.getAllSales(userId).map { sales ->
            sales.groupBy { sale ->
                dateFormat.format(Date(sale.date))
            }
        },
        _selectedDate
    ) { groupedSales, selectedDate ->
        SalesCalendarState(
            salesByDate = groupedSales,
            selectedDate = selectedDate,
            selectedDateSales = groupedSales[selectedDate] ?: emptyList()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SalesCalendarState()
    )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }
}

class SalesCalendarViewModelFactory(private val saleDao: SaleDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalesCalendarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SalesCalendarViewModel(saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
