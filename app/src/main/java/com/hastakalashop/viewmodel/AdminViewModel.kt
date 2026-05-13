package com.hastakalashop.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PropertyName
import com.google.firebase.storage.FirebaseStorage
import android.net.Uri
import kotlinx.coroutines.tasks.await
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.util.UUID
import com.hastakalashop.viewmodel.CustomerOrder
import com.hastakalashop.data.StockDao
import com.hastakalashop.data.ExpenseDao
import com.hastakalashop.data.StockHistoryEntity
import com.hastakalashop.data.ExpenseEntity
import androidx.lifecycle.ViewModelProvider

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val disabled: Boolean = false,
    var totalSalesAmount: Double = 0.0,
    var totalSalesCount: Int = 0
)

data class ProductProfile(
    val id: String = "",
    @get:PropertyName("name") @set:PropertyName("name")
    var productName: String = "",
    val colors: List<String> = emptyList(),
    val price: Int = 0,
    val imageUrl: String = "",
    val rating: Float = 5.0f,
    val category: String = "Other"
)

class AdminViewModel(
    private val stockDao: StockDao? = null,
    private val expenseDao: ExpenseDao? = null
) : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    var users by mutableStateOf<List<UserProfile>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var orders by mutableStateOf<List<CustomerOrder>>(emptyList())
        private set

    var productAddSuccess by mutableStateOf(false)
        private set

    var productAddError by mutableStateOf<String?>(null)
        private set

    init {
        fetchUsers()
        fetchOrders()
    }

    private fun fetchOrders() {
        db.collection("orders")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val fetchedOrders = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(CustomerOrder::class.java)?.copy(
                            orderId = doc.id,
                            status = doc.getString("status") ?: "Placed"
                        )
                    }.sortedByDescending { it.timestamp }
                    orders = fetchedOrders
                }
            }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        db.collection("orders").document(orderId).update("status", newStatus)
    }

    private fun fetchUsers() {
        isLoading = true
        errorMessage = null
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                val fetchedUsers = result.documents.mapNotNull { doc ->
                    doc.toObject(UserProfile::class.java)?.copy(uid = doc.id)
                }
                users = fetchedUsers
                fetchSalesDataForUsers()
            }
            .addOnFailureListener { e ->
                errorMessage = e.message ?: "Failed to fetch users"
                isLoading = false
            }
    }

    private fun fetchSalesDataForUsers() {
        db.collection("sales")
            .get()
            .addOnSuccessListener { salesResult ->
                val salesByUid = mutableMapOf<String, Pair<Double, Int>>()
                for (doc in salesResult.documents) {
                    val uid = doc.getString("userId") ?: continue
                    val price = doc.getDouble("price") ?: 0.0
                    val current = salesByUid[uid] ?: Pair(0.0, 0)
                    salesByUid[uid] = Pair(current.first + price, current.second + 1)
                }
                
                users = users.map { user ->
                    val stats = salesByUid[user.uid]
                    if (stats != null) {
                        user.copy(totalSalesAmount = stats.first, totalSalesCount = stats.second)
                    } else {
                        user
                    }
                }
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }

    fun toggleUserStatus(uid: String, isDisabled: Boolean) {
        db.collection("users").document(uid).update("disabled", isDisabled)
            .addOnSuccessListener {
                users = users.map { if (it.uid == uid) it.copy(disabled = isDisabled) else it }
            }
    }

    fun addProduct(
        name: String, 
        colors: List<String>, 
        price: Int, 
        imageUri: Uri?,
        costPrice: Int = 0,
        initialStock: Int = 0,
        rating: Float = 5.0f,
        category: String = "Other"
    ) {
        isLoading = true
        viewModelScope.launch {
            try {
                val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                val id = db.collection("products").document().id
                var imageUrl = ""
                
                if (imageUri != null) {
                    if (imageUri.scheme == "preset") {
                        imageUrl = imageUri.toString()
                    } else {
                        val storageRef = FirebaseStorage.getInstance().reference.child("product_images/$id.jpg")
                        storageRef.putFile(imageUri).await()
                        imageUrl = storageRef.downloadUrl.await().toString()
                    }
                }

                val product = ProductProfile(id, name, colors, price, imageUrl, rating, category)
                db.collection("products").document(id).set(product).await()
                
                // Record Expense if costPrice > 0
                if (costPrice > 0 && expenseDao != null) {
                    expenseDao.insertExpense(
                        ExpenseEntity(
                            name = "Initial Stock: $name",
                            amount = (costPrice * initialStock),
                            date = System.currentTimeMillis(),
                            userId = userId
                        )
                    )
                }

                // Initialize Stock if initialStock > 0
                if (initialStock > 0 && stockDao != null) {
                    stockDao.insertStockHistory(
                        StockHistoryEntity(
                            productName = name,
                            color = colors.firstOrNull() ?: "Default",
                            quantityChange = initialStock,
                            date = System.currentTimeMillis(),
                            userId = userId
                        )
                    )
                }

                productAddSuccess = true
                productAddError = null
            } catch (e: Exception) {
                productAddError = e.message ?: "Failed to add product"
                productAddSuccess = false
            } finally {
                isLoading = false
            }
        }
    }

    fun dismissProductStatus() {
        productAddSuccess = false
        productAddError = null
    }
}

class AdminViewModelFactory(
    private val stockDao: StockDao,
    private val expenseDao: ExpenseDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(stockDao, expenseDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
