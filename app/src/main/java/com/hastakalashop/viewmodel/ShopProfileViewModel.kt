package com.hastakalashop.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.hastakalashop.data.ShopProfile
import com.hastakalashop.data.ShopProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.google.firebase.auth.FirebaseAuth
import com.hastakalashop.data.WorkerDao
import com.hastakalashop.data.WorkerEntity
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
data class ShopProfileState(
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val isSaved: Boolean = false,
    val workers: List<WorkerEntity> = emptyList(),
    val newWorkerName: String = "",
    val newWorkerPin: String = ""
)


class ShopProfileViewModel(private val repository: ShopProfileRepository, private val workerDao: WorkerDao) : ViewModel() {
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _uiState = MutableStateFlow(ShopProfileState())
    val uiState: StateFlow<ShopProfileState> = _uiState.asStateFlow()

    init {
        loadProfile()
        loadWorkers()
    }

    private fun loadWorkers() {
        if (userId.isNotEmpty()) {
            viewModelScope.launch {
                workerDao.getAllWorkers(userId).collect { workers ->
                    _uiState.update { it.copy(workers = workers) }
                }
            }
        }
    }

    private fun loadProfile() {
        val profile = repository.getShopProfile()
        _uiState.update { 
            it.copy(
                name = profile.name,
                address = profile.address,
                phone = profile.phone
            )
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, isSaved = false) }
    }

    fun updateAddress(address: String) {
        _uiState.update { it.copy(address = address, isSaved = false) }
    }

    fun updatePhone(phone: String) {
        _uiState.update { it.copy(phone = phone, isSaved = false) }
    }

    fun saveProfile() {
        val state = _uiState.value
        repository.saveShopProfile(ShopProfile(state.name, state.address, state.phone))
        _uiState.update { it.copy(isSaved = true) }
    }

    fun dismissSaved() {
        _uiState.update { it.copy(isSaved = false) }
    }

    fun updateNewWorkerName(name: String) {
        _uiState.update { it.copy(newWorkerName = name) }
    }

    fun updateNewWorkerPin(pin: String) {
        if (pin.length <= 4) {
            _uiState.update { it.copy(newWorkerPin = pin) }
        }
    }

    fun addWorker() {
        val state = _uiState.value
        if (state.newWorkerName.isNotBlank() && state.newWorkerPin.length == 4) {
            viewModelScope.launch {
                val worker = WorkerEntity(name = state.newWorkerName.trim(), pin = state.newWorkerPin, userId = userId)
                workerDao.insertWorker(worker)
                _uiState.update { it.copy(newWorkerName = "", newWorkerPin = "") }
            }
        }
    }
}

class ShopProfileViewModelFactory(private val context: Context, private val workerDao: WorkerDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShopProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShopProfileViewModel(ShopProfileRepository(context), workerDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
