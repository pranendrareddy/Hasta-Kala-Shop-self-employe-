package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hastakalashop.data.CustomerDao
import com.hastakalashop.data.CustomerEntity
import com.hastakalashop.data.SaleDao
import com.hastakalashop.data.SaleEntity
import com.hastakalashop.data.StockDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.google.firebase.firestore.FirebaseFirestore
import com.hastakalashop.model.Product

data class BasketItem(
    val productName: String,
    val color: String,
    val price: Int,
    val imageUrl: String = "",
    val quantity: Int = 1,
    val discount: Int = 0,
    val taxAmount: Int = 0,
    val finalPrice: Int = 0
)

data class QuickBillState(
    val products: List<Product> = emptyList(),
    val customers: List<CustomerEntity> = emptyList(),
    val basket: List<BasketItem> = emptyList(),
    val selectedProduct: String = "",
    val selectedColor: String = "",
    val priceInput: String = "",
    val discountInput: String = "",
    val applyTax: Boolean = false,
    val selectedCustomerName: String = "",
    val isNewCustomer: Boolean = false,
    val newCustomerName: String = "",
    val newCustomerPhone: String = "",
    val isPaid: Boolean = true,
    val customerTotalDue: Int = 0,
    val availableStock: Int? = null,
    val showSuccess: Boolean = false,
    val stockAlertMessage: String? = null,
    val savedSaleId: Long? = null,
    val showPublishSuccess: Boolean = false
)

class QuickBillViewModel(
    private val saleDao: SaleDao,
    private val customerDao: CustomerDao,
    private val stockDao: StockDao
) : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val _uiState = MutableStateFlow(QuickBillState())
    val uiState: StateFlow<QuickBillState> = _uiState.asStateFlow()

    init {
        fetchProducts()
        fetchCustomers()
    }

    private fun fetchCustomers() {
        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        viewModelScope.launch {
            customerDao.getAllCustomers(userId).collect {
                _uiState.update { state -> state.copy(customers = it) }
            }
        }
    }

    private fun fetchProducts() {
        val defaultColors = listOf("Red", "Blue", "Green", "Yellow", "Orange", "Black")
        val defaultProducts = listOf(
            Product("Banana Fiber Bag", defaultColors, 450, "preset://banana_fiber_bag"),
            Product("Keychain", defaultColors, 75, "preset://keychain"),
            Product("Basket", defaultColors, 250, "preset://basket"),
            Product("Hand Purse", defaultColors, 550, "preset://leather_handbag"),
            Product("Pen Stand", defaultColors, 120, "preset://pen_stand"),
            Product("Wall Hanging", defaultColors, 220, "preset://wall_hanging"),
            Product("Flower Vase", defaultColors, 180, "preset://flower_vase"),
            Product("Decorative Plate", defaultColors, 220, "preset://decorative_plate")
        )
        
        db.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _uiState.update { it.copy(products = defaultProducts) }
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val fetchedProducts = snapshot.documents.mapNotNull { doc ->
                        val name = doc.getString("name") ?: ""
                        val colors = (doc.get("colors") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                        val imageUrl = doc.getString("imageUrl") ?: ""
                        if (name.isNotBlank()) Product(name, colors, 0, imageUrl) else null
                    }
                    
                    // Combine default products with fetched products, avoiding duplicates
                    val combined = defaultProducts.toMutableList()
                    for (fetched in fetchedProducts) {
                        val index = combined.indexOfFirst { it.productName.equals(fetched.productName, ignoreCase = true) }
                        if (index != -1) {
                            val existing = combined[index]
                            combined[index] = fetched.copy(
                                imageUrl = if (fetched.imageUrl.isBlank()) existing.imageUrl else fetched.imageUrl,
                                price = if (fetched.price == 0) existing.price else fetched.price
                            )
                        } else {
                            combined.add(fetched)
                        }
                    }
                    _uiState.update { it.copy(products = combined) }
                }
            }
    }

    fun selectProduct(product: String) {
        _uiState.update { it.copy(selectedProduct = product, selectedColor = "", availableStock = null) }
        calculateCurrentStock(product, "")
    }

    fun selectColor(color: String) {
        _uiState.update { it.copy(selectedColor = color) }
        calculateCurrentStock(_uiState.value.selectedProduct, color)
    }

    private fun calculateCurrentStock(productName: String, color: String) {
        if (productName.isBlank()) return
        val productProfile = _uiState.value.products.find { it.productName == productName }
        val hasColors = productProfile?.colors?.isNotEmpty() == true
        if (hasColors && color.isBlank()) return

        viewModelScope.launch {
            val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
            val totalAdded = stockDao.getTotalAddedStock(productName, color, userId) ?: 0
            val salesCount = saleDao.getSalesCount(productName, color, userId)
            val initialStock = 10 // Based on previous assumption
            val currentStock = initialStock + totalAdded - salesCount
            _uiState.update { it.copy(availableStock = currentStock) }
        }
    }

    fun updatePrice(price: String) {
        _uiState.update { it.copy(priceInput = price) }
    }

    fun updateDiscount(discount: String) {
        _uiState.update { it.copy(discountInput = discount) }
    }

    fun toggleTax(apply: Boolean) {
        _uiState.update { it.copy(applyTax = apply) }
    }

    fun selectCustomer(name: String) {
        val customer = _uiState.value.customers.find { it.name == name }
        val phone = customer?.phone ?: ""
        
        _uiState.update { 
            it.copy(
                selectedCustomerName = name, 
                isNewCustomer = false,
                newCustomerPhone = phone // Auto-fill phone for display if needed
            ) 
        }
        
        viewModelScope.launch {
            val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
            val totalDue = saleDao.getTotalDueForCustomer(name, userId) ?: 0
            _uiState.update { it.copy(customerTotalDue = totalDue) }
        }
    }

    fun togglePaymentStatus(isPaid: Boolean) {
        _uiState.update { it.copy(isPaid = isPaid) }
    }

    fun toggleNewCustomer(isNew: Boolean) {
        _uiState.update { it.copy(isNewCustomer = isNew) }
    }

    fun updateNewCustomerInfo(name: String, phone: String) {
        _uiState.update { it.copy(newCustomerName = name, newCustomerPhone = phone) }
    }

    fun addToBasket() {
        val state = _uiState.value
        val originalPrice = state.priceInput.toIntOrNull() ?: 0
        val discount = state.discountInput.toIntOrNull() ?: 0
        val discountedPrice = maxOf(0, originalPrice - discount)
        val taxAmount = if (state.applyTax) (discountedPrice * 0.18).toInt() else 0
        val finalPrice = discountedPrice + taxAmount

        if (state.selectedProduct.isNotEmpty() && originalPrice > 0) {
            val productProfile = state.products.find { it.productName == state.selectedProduct }
            val newItem = BasketItem(
                productName = state.selectedProduct,
                color = state.selectedColor,
                price = originalPrice,
                imageUrl = productProfile?.imageUrl ?: "",
                discount = discount,
                taxAmount = taxAmount,
                finalPrice = finalPrice
            )
            _uiState.update { it.copy(
                basket = it.basket + newItem,
                selectedProduct = "",
                selectedColor = "",
                priceInput = "",
                discountInput = "",
                applyTax = false,
                availableStock = null
            ) }
        }
    }

    fun removeFromBasket(item: BasketItem) {
        _uiState.update { it.copy(basket = it.basket - item) }
    }

    fun saveSale() {
        val state = _uiState.value
        val basket = state.basket
        
        if (basket.isEmpty() && state.selectedProduct.isNotEmpty()) {
            // If basket is empty but a product is selected, add it to basket first
            addToBasket()
            saveSale()
            return
        }

        if (basket.isNotEmpty() && (if (state.isNewCustomer) state.newCustomerName.isNotBlank() else state.selectedCustomerName.isNotBlank())) {
            viewModelScope.launch {
                val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                var finalCustomerName = state.selectedCustomerName
                
                if (state.isNewCustomer && state.newCustomerName.isNotBlank()) {
                    finalCustomerName = state.newCustomerName
                    customerDao.insertCustomer(
                        CustomerEntity(
                            name = state.newCustomerName,
                            phone = state.newCustomerPhone,
                            userId = userId
                        )
                    )
                }

                var firstSaleId: Long? = null
                val timestamp = System.currentTimeMillis()

                basket.forEach { item ->
                    val productProfile = state.products.find { it.productName == item.productName }
                    val costPrice = productProfile?.costPrice ?: 0
                    val profit = item.finalPrice - costPrice
                    
                    val sale = SaleEntity(
                        productName = item.productName,
                        color = item.color,
                        price = item.finalPrice,
                        quantity = item.quantity,
                        date = timestamp,
                        customerName = finalCustomerName,
                        userId = userId,
                        profit = profit,
                        isPaid = state.isPaid,
                        originalPrice = item.price,
                        discount = item.discount,
                        taxAmount = item.taxAmount
                    )
                    val saleId = saleDao.insertSale(sale)
                    if (firstSaleId == null) firstSaleId = saleId
                    
                    // Backup to Firestore
                    if (userId.isNotEmpty()) {
                        db.collection("users").document(userId).collection("sales")
                            .document(saleId.toString())
                            .set(sale.copy(id = saleId.toInt()))
                    }
                }
                
                _uiState.update { 
                    it.copy(
                        showSuccess = true,
                        basket = emptyList(),
                        savedSaleId = firstSaleId
                    )
                }
            }
        }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(
            selectedProduct = "",
            selectedColor = "",
            priceInput = "",
            discountInput = "",
            applyTax = false,
            selectedCustomerName = "",
            isNewCustomer = false,
            newCustomerName = "",
            newCustomerPhone = "",
            isPaid = true,
            customerTotalDue = 0,
            showSuccess = false,
            stockAlertMessage = null,
            savedSaleId = null
        ) } // Reset form but keep products
    }

    fun publishToCustomerApp() {
        val state = _uiState.value
        val productProfile = state.products.find { it.productName == state.selectedProduct } ?: return
        
        val originalPrice = state.priceInput.toIntOrNull() ?: 0
        val discount = state.discountInput.toIntOrNull() ?: 0
        val discountedPrice = maxOf(0, originalPrice - discount)
        val taxAmount = if (state.applyTax) (discountedPrice * 0.18).toInt() else 0
        val finalPrice = discountedPrice + taxAmount

        if (state.selectedProduct.isNotEmpty() && finalPrice > 0) {
            val colorsList = productProfile.colors
            
            val id = db.collection("products").document().id
            val data = mapOf(
                "id" to id,
                "name" to state.selectedProduct,
                "colors" to colorsList,
                "price" to finalPrice,
                "imageUrl" to productProfile.imageUrl
            )
            
            db.collection("products").document(id).set(data)
                .addOnSuccessListener {
                    _uiState.update { it.copy(showPublishSuccess = true) }
                }
        }
    }

    fun dismissPublishSuccess() {
        _uiState.update { it.copy(showPublishSuccess = false) }
    }
}

class QuickBillViewModelFactory(
    private val saleDao: SaleDao,
    private val customerDao: CustomerDao,
    private val stockDao: StockDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuickBillViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuickBillViewModel(saleDao, customerDao, stockDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
