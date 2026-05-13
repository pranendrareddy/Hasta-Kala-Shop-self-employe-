package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hastakalashop.data.StockDao
import com.hastakalashop.data.StockHistoryEntity
import com.hastakalashop.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddStockState(
    val products: List<Product> = emptyList(),
    val selectedProduct: String = "",
    val selectedColor: String = "",
    val quantityInput: String = "",
    val showSuccess: Boolean = false
)

class StockViewModel(private val stockDao: StockDao) : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _addStockState = MutableStateFlow(AddStockState())
    val addStockState: StateFlow<AddStockState> = _addStockState.asStateFlow()

    val stockHistory: StateFlow<List<StockHistoryEntity>> = if (userId.isNotEmpty()) {
        stockDao.getAllStockHistory(userId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    } else {
        MutableStateFlow(emptyList())
    }

    init {
        fetchProducts()
    }

    private fun fetchProducts() {
        val defaultColors = listOf("Red", "Blue", "Green", "Yellow", "Orange", "Black")
        val defaultProducts = listOf(
            Product("Banana Fiber Bag", defaultColors),
            Product("Keychain", defaultColors),
            Product("Basket", defaultColors),
            Product("Hand Purse", defaultColors),
            Product("Wall Hanging", defaultColors),
            Product("Pen Stand", defaultColors),
            Product("Flower Vase", defaultColors),
            Product("Decorative Plate", defaultColors)
        )

        db.collection("products")
            .get()
            .addOnSuccessListener { result ->
                val fetchedProducts = result.documents.mapNotNull { doc ->
                    doc.toObject(Product::class.java)
                }

                if (fetchedProducts.isEmpty()) {
                    _addStockState.update { it.copy(products = defaultProducts) }
                } else {
                    _addStockState.update { it.copy(products = fetchedProducts) }
                }
            }
            .addOnFailureListener {
                _addStockState.update { it.copy(products = defaultProducts) }
            }
    }

    fun selectProduct(product: String) {
        _addStockState.update { it.copy(selectedProduct = product, selectedColor = "") }
    }

    fun selectColor(color: String) {
        _addStockState.update { it.copy(selectedColor = color) }
    }

    fun updateQuantity(quantity: String) {
        _addStockState.update { it.copy(quantityInput = quantity) }
    }

    fun addStock() {
        val state = _addStockState.value
        val productProfile = state.products.find { it.productName == state.selectedProduct }
        val hasColors = productProfile?.colors?.isNotEmpty() == true

        val qty = state.quantityInput.toIntOrNull()

        if (state.selectedProduct.isNotEmpty() &&
            (!hasColors || state.selectedColor.isNotEmpty()) &&
            qty != null && qty != 0
        ) {
            viewModelScope.launch {
                val stockHistoryEntity = StockHistoryEntity(
                    productName = state.selectedProduct,
                    color = state.selectedColor,
                    quantityChange = qty,
                    date = System.currentTimeMillis(),
                    userId = userId
                )
                stockDao.insertStockHistory(stockHistoryEntity)
                
                _addStockState.update {
                    it.copy(showSuccess = true)
                }
            }
        }
    }

    fun dismissSuccess() {
        _addStockState.update {
            it.copy(
                selectedProduct = "",
                selectedColor = "",
                quantityInput = "",
                showSuccess = false
            )
        }
    }
}

class StockViewModelFactory(private val stockDao: StockDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StockViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StockViewModel(stockDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
