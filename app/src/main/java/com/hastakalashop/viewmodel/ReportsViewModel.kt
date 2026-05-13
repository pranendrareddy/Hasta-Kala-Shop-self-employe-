package com.hastakalashop.viewmodel

import android.content.Context
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hastakalashop.data.SaleDao
import com.hastakalashop.data.SaleEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.flow.combine
import com.hastakalashop.data.ExpenseDao

data class ReportsState(
    val bestSellingProduct: String = "N/A",
    val bestSellingColor: String = "N/A",
    val totalMonthlyIncome: Int = 0,
    val totalMonthlyExpenses: Int = 0,
    val netProfit: Int = 0,
    val totalSalesCount: Int = 0,
    val sales: List<SaleEntity> = emptyList(),
    val leastSellingProduct: String = "N/A",
    val bestSellingDay: String = "N/A",
    val lastMonthIncome: Int = 0,
    val topCustomer: String = "N/A",
    val smartSuggestions: List<String> = emptyList()
)


class ReportsViewModel(private val saleDao: SaleDao, private val expenseDao: ExpenseDao) : ViewModel() {
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val rawSales = if (userId.isNotEmpty()) saleDao.getAllSales(userId) else kotlinx.coroutines.flow.emptyFlow()
    private val rawExpenses = if (userId.isNotEmpty()) expenseDao.getAllExpenses(userId) else kotlinx.coroutines.flow.emptyFlow()

    val uiState: StateFlow<ReportsState> = combine(rawSales, rawExpenses) { sales, expenses ->
        val productCounts = sales.groupingBy { it.productName }.eachCount()
        val bestProduct = productCounts.maxByOrNull { it.value }?.key ?: "N/A"
        val leastProduct = productCounts.minByOrNull { it.value }?.key ?: "N/A"

        val colorCounts = sales.filter { it.color.isNotBlank() }.groupingBy { it.color }.eachCount()
        val bestColor = colorCounts.maxByOrNull { it.value }?.key ?: "N/A"

        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        val monthlyIncome = sales.filter { sale ->
            calendar.timeInMillis = sale.date
            calendar.get(Calendar.MONTH) == currentMonth && calendar.get(Calendar.YEAR) == currentYear
        }.sumOf { it.price }
        
        val monthlyExpenses = expenses.filter { expense ->
            calendar.timeInMillis = expense.date
            calendar.get(Calendar.MONTH) == currentMonth && calendar.get(Calendar.YEAR) == currentYear
        }.sumOf { it.amount }
        
        val lastMonthIncome = sales.filter { sale ->
            calendar.timeInMillis = sale.date
            val saleMonth = calendar.get(Calendar.MONTH)
            val saleYear = calendar.get(Calendar.YEAR)
            if (currentMonth == 0) {
                saleMonth == 11 && saleYear == currentYear - 1
            } else {
                saleMonth == currentMonth - 1 && saleYear == currentYear
            }
        }.sumOf { it.price }

        val dayCounts = sales.groupingBy { sale -> 
            SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(sale.date))
        }.eachCount()
        val bestDay = dayCounts.maxByOrNull { it.value }?.key ?: "N/A"
        
        val customerTotals = sales.groupBy { it.customerName }
            .mapValues { entry -> entry.value.sumOf { it.price } }
        val topCustomer = customerTotals.filterKeys { it.isNotBlank() }.maxByOrNull { it.value }?.key ?: "N/A"
        
        val suggestions = mutableListOf<String>()
        if (bestProduct != "N/A" && bestColor != "N/A") {
            suggestions.add("You should make more $bestColor $bestProduct")
        } else if (bestProduct != "N/A") {
            suggestions.add("You should make more $bestProduct")
        }
        
        if (leastProduct != "N/A" && leastProduct != bestProduct) {
            suggestions.add("$leastProduct are not selling well this month")
        }

        ReportsState(
            bestSellingProduct = bestProduct,
            bestSellingColor = bestColor,
            totalMonthlyIncome = monthlyIncome,
            totalMonthlyExpenses = monthlyExpenses,
            netProfit = monthlyIncome - monthlyExpenses,
            totalSalesCount = sales.size,
            sales = sales,
            leastSellingProduct = leastProduct,
            bestSellingDay = bestDay,
            lastMonthIncome = lastMonthIncome,
            topCustomer = topCustomer,
            smartSuggestions = suggestions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportsState()
    )

    fun exportSalesToCsv(context: Context, onComplete: (android.net.Uri?) -> Unit) {
        viewModelScope.launch {
            try {
                val sales = uiState.value.sales
                val file = File(context.cacheDir, "sales_report.csv")
                val writer = FileWriter(file)
                
                writer.append("Date,Customer Name,Product Name,Color,Price\n")
                
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                
                sales.forEach { sale ->
                    val dateStr = dateFormat.format(Date(sale.date))
                    writer.append("${dateStr},\"${sale.customerName}\",\"${sale.productName}\",\"${sale.color}\",${sale.price}\n")
                }
                
                writer.flush()
                writer.close()

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                onComplete(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(null)
            }
        }
    }
}

class ReportsViewModelFactory(private val saleDao: SaleDao, private val expenseDao: ExpenseDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReportsViewModel(saleDao, expenseDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
