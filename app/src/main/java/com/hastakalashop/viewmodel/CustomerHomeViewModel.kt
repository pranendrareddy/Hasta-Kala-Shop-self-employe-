package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PropertyName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CustomerProduct(
    val id: String = "",
    @get:PropertyName("name") @set:PropertyName("name")
    var productName: String = "",
    val price: Int = 0,
    val imageUrl: String = "",
    val colors: List<String> = emptyList(),
    val category: String = "Other",
    val rating: Float = 5.0f
)

data class CustomerOrder(
    val orderId: String = "",
    val productName: String = "",
    val price: Long = 0L,
    val deliveryFee: Int = 0,
    val address: String = "",
    val deliveryDays: Int = 0,
    val status: String = "Placed",
    val timestamp: Long = 0L,
    val userId: String = ""
)

class CustomerHomeViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _allProducts = MutableStateFlow<List<CustomerProduct>>(emptyList())
    
    private val _products = MutableStateFlow<List<CustomerProduct>>(emptyList())
    val products: StateFlow<List<CustomerProduct>> = _products.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _orders = MutableStateFlow<List<CustomerOrder>>(emptyList())
    val orders: StateFlow<List<CustomerOrder>> = _orders.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf("All", "Bags", "Baskets", "Keychains", "Home Decor", "Other")

    init {
        fetchProducts()
    }

    private val localFallbackProducts = listOf(
        CustomerProduct(id = "fb1", productName = "Banana Fiber Bag", price = 1200, imageUrl = "preset://banana_fiber_bag", category = "Bags", rating = 4.8f),
        CustomerProduct(id = "fb2", productName = "Handwoven Basket", price = 850, imageUrl = "preset://basket", category = "Baskets", rating = 4.5f),
        CustomerProduct(id = "fb3", productName = "Decorative Plate", price = 2200, imageUrl = "preset://decorative_plate", category = "Home Decor", rating = 5.0f)
    )

    private fun fetchProducts() {
        _isLoading.value = true
        android.util.Log.d("CustomerHomeVM", "Fetching products from Firestore...")
        db.collection("products")
            .get()
            .addOnSuccessListener { result ->
                android.util.Log.d("CustomerHomeVM", "Fetch success. Documents count: ${result.size()}")
                if (result.isEmpty) {
                    android.util.Log.d("CustomerHomeVM", "Collection is empty, using fallback and seeding...")
                    _allProducts.value = localFallbackProducts
                    filterProducts()
                    _isLoading.value = false
                    seedProducts()
                } else {
                    val fetchedProducts = result.documents.mapNotNull { doc ->
                        try {
                            doc.toObject(CustomerProduct::class.java)?.copy(
                                id = doc.id,
                                category = doc.getString("category") ?: "Other"
                            )
                        } catch (e: Exception) {
                            android.util.Log.e("CustomerHomeVM", "Error parsing product: ${doc.id}", e)
                            null
                        }
                    }
                    
                    if (fetchedProducts.isEmpty()) {
                        _allProducts.value = localFallbackProducts
                    } else {
                        _allProducts.value = fetchedProducts
                    }
                    
                    android.util.Log.d("CustomerHomeVM", "Parsed ${fetchedProducts.size} products successfully")
                    filterProducts()
                    _isLoading.value = false
                }
            }
            .addOnFailureListener { e ->
                android.util.Log.e("CustomerHomeVM", "Fetch failed, using fallback", e)
                _allProducts.value = localFallbackProducts
                filterProducts()
                _isLoading.value = false
            }
    }

    private fun seedProducts() {
        val sampleProducts = listOf(
            mapOf(
                "name" to "Banana Fiber Bag",
                "price" to 1200,
                "imageUrl" to "preset://banana_fiber_bag",
                "category" to "Bags",
                "rating" to 4.8f,
                "colors" to listOf("Natural", "Brown")
            ),
            mapOf(
                "name" to "Handwoven Basket",
                "price" to 850,
                "imageUrl" to "preset://basket",
                "category" to "Baskets",
                "rating" to 4.5f,
                "colors" to listOf("Straw", "White")
            ),
            mapOf(
                "name" to "Decorative Plate",
                "price" to 2200,
                "imageUrl" to "preset://decorative_plate",
                "category" to "Home Decor",
                "rating" to 5.0f,
                "colors" to listOf("Blue", "Gold")
            )
        )

        val batch = db.batch()
        sampleProducts.forEach { productMap ->
            val docRef = db.collection("products").document()
            batch.set(docRef, productMap)
        }

        batch.commit().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                android.util.Log.d("CustomerHomeVM", "Seeding successful")
                fetchProducts()
            } else {
                android.util.Log.e("CustomerHomeVM", "Seeding failed", task.exception)
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        filterProducts()
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        filterProducts()
    }

    private fun filterProducts() {
        val query = _searchQuery.value.lowercase()
        val category = _selectedCategory.value

        _products.value = _allProducts.value.filter { product ->
            val matchesQuery = product.productName.lowercase().contains(query)
            val matchesCategory = category == "All" || product.category == category
            matchesQuery && matchesCategory
        }
    }

    fun fetchOrders(userId: String) {
        if (userId.isEmpty()) return
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val fetchedOrders = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(CustomerOrder::class.java)?.copy(status = doc.getString("status") ?: "Placed")
                    }.sortedByDescending { it.timestamp }
                    _orders.value = fetchedOrders
                }
            }
    }
}
