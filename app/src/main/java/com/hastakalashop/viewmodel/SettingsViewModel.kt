package com.hastakalashop.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hastakalashop.data.SaleDao
import com.hastakalashop.data.SaleEntity
import com.hastakalashop.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val saleDao: SaleDao
) : ViewModel() {

    val isDarkTheme: StateFlow<Boolean> = repository.isDarkThemeFlow
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun toggleTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!isDarkTheme.value)
        }
    }

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()



    fun syncToCloud() {
        viewModelScope.launch {
            val user = auth.currentUser
            if (user == null) {
                _syncMessage.value = "User not logged in."
                return@launch
            }
            try {
                _syncMessage.value = "Syncing..."
                val localSales = saleDao.getAllSales(user.uid).first()
                val batch = db.batch()
                var count = 0
                for (sale in localSales) {
                    val docRef = db.collection("sales").document(sale.id.toString())
                    val saleMap = hashMapOf(
                        "id" to sale.id,
                        "productName" to sale.productName,
                        "color" to sale.color,
                        "price" to sale.price,
                        "customerName" to sale.customerName,
                        "date" to sale.date,
                        "isPaid" to sale.isPaid,
                        "userId" to user.uid
                    )
                    batch.set(docRef, saleMap)
                    count++
                }
                batch.commit().await()
                _syncMessage.value = "Successfully backed up $count records."
            } catch (e: Exception) {
                _syncMessage.value = "Sync failed: ${e.message}"
            }
        }
    }

    fun restoreFromCloud() {
        viewModelScope.launch {
            val user = auth.currentUser
            if (user == null) {
                _syncMessage.value = "User not logged in."
                return@launch
            }
            try {
                _syncMessage.value = "Restoring..."
                val result = db.collection("sales")
                    .whereEqualTo("userId", user.uid)
                    .get()
                    .await()
                
                var count = 0
                for (doc in result.documents) {
                    val id = doc.getLong("id") ?: continue
                    val productName = doc.getString("productName") ?: ""
                    val color = doc.getString("color") ?: ""
                    val price = doc.getDouble("price")?.toInt() ?: 0
                    val customerName = doc.getString("customerName") ?: ""
                    val date = doc.getLong("date") ?: System.currentTimeMillis()
                    val isPaid = doc.getBoolean("isPaid") ?: true

                    val entity = SaleEntity(
                        id = id.toInt(),
                        productName = productName,
                        color = color,
                        price = price,
                        customerName = customerName,
                        date = date,
                        isPaid = isPaid,
                        userId = user.uid
                    )
                    saleDao.insertSale(entity)
                    count++
                }
                _syncMessage.value = "Successfully restored $count records."
            } catch (e: Exception) {
                _syncMessage.value = "Restore failed: ${e.message}"
            }
        }
    }

    fun dismissMessage() {
        _syncMessage.value = null
    }
}

class SettingsViewModelFactory(
    private val context: Context,
    private val saleDao: SaleDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(SettingsRepository(context), saleDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
