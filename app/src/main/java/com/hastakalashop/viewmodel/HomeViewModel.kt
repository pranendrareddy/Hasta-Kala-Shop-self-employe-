package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hastakalashop.data.SaleDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class FeaturedProduct(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val colors: List<String> = emptyList(),
    val price: Int = 0,
    val rating: Float = 5.0f
)

data class HomeSummaryState(
    val todaySalesCount: Int = 0,
    val todayIncome: Int = 0,
    val monthlyIncomeAmount: Int = 0,
    val monthlyIncomeTarget: Int = 50000,
    val bestSellingProduct: String = "N/A",
    val lowStockItemsCount: Int = 0,
    val smartInsights: List<String> = emptyList()
)

class HomeViewModel(private val saleDao: SaleDao) : ViewModel() {

    private val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

    private val _featuredProducts = MutableStateFlow<List<FeaturedProduct>>(emptyList())
    val featuredProducts: StateFlow<List<FeaturedProduct>> = _featuredProducts

    init {
        fetchProducts()
    }

    private fun fetchProducts() {
        db.collection("products").get()
            .addOnSuccessListener { result ->
                val firestoreProducts = result.documents.mapNotNull { doc ->
                    doc.toObject(FeaturedProduct::class.java)?.copy(id = doc.id)
                }
                
                // Add sample premium products to ensure a rich UI
                val sampleProducts = listOf(
                    FeaturedProduct(
                        id = "sample_1",
                        name = "Banana Fiber Wall Hanging",
                        price = 1200,
                        rating = 4.8f,
                        imageUrl = "preset://wall_hanging",
                        colors = listOf("Natural", "Brown")
                    ),
                    FeaturedProduct(
                        id = "sample_2",
                        name = "Handwoven Flower Vase",
                        price = 850,
                        rating = 4.9f,
                        imageUrl = "preset://flower_vase",
                        colors = listOf("Natural")
                    ),
                    FeaturedProduct(
                        id = "sample_3",
                        name = "Eco-friendly Purse",
                        price = 1500,
                        rating = 4.7f,
                        imageUrl = "preset://purse",
                        colors = listOf("Natural", "Cream")
                    ),
                    FeaturedProduct(
                        id = "sample_4",
                        name = "Decorative Fiber Plate",
                        price = 600,
                        rating = 5.0f,
                        imageUrl = "preset://decorative_plate",
                        colors = listOf("Natural")
                    )
                )
                
                _featuredProducts.value = (sampleProducts + firestoreProducts).distinctBy { it.name }
            }
    }

    val summaryState: StateFlow<HomeSummaryState> = run {
        val calendar = Calendar.getInstance()
        
        // Today boundaries
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val todayEnd = calendar.timeInMillis
        
        // Month boundaries
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val monthStart = calendar.timeInMillis
        
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val monthEnd = calendar.timeInMillis

        val todaySalesFlow = saleDao.getTotalSales(todayStart, todayEnd)
        val todayIncomeFlow = saleDao.getIncome(todayStart, todayEnd)
        val monthlyIncomeFlow = saleDao.getIncome(monthStart, monthEnd)
        val bestSellersFlow = saleDao.getBestSellers()

        kotlinx.coroutines.flow.combine(
            todaySalesFlow,
            todayIncomeFlow,
            monthlyIncomeFlow,
            bestSellersFlow
        ) { todaySales, todayIncome, monthlyIncome, bestSellers ->
            val bestSeller = bestSellers.firstOrNull()
            val bestSellingText = if (bestSeller != null) {
                "${bestSeller.productName} (${bestSeller.qty})"
            } else "N/A"

            HomeSummaryState(
                todaySalesCount = todaySales ?: 0,
                todayIncome = todayIncome ?: 0,
                monthlyIncomeAmount = monthlyIncome ?: 0,
                bestSellingProduct = bestSellingText,
                smartInsights = listOf("Top item: $bestSellingText")
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeSummaryState()
        )
    }
}

class HomeViewModelFactory(private val saleDao: SaleDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
