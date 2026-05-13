package com.hastakalashop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hastakalashop.data.AppDatabase
import com.hastakalashop.data.PayoutEntity
import com.hastakalashop.data.WorkerEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PayoutUiState(
    val workers: List<WorkerEntity> = emptyList(),
    val selectedWorkerId: Int? = null,
    val payouts: List<PayoutEntity> = emptyList(),
    val isLoading: Boolean = false
)

class ArtisanPayoutViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val workerDao = db.workerDao()
    private val payoutDao = db.payoutDao()

    private val _uiState = MutableStateFlow(PayoutUiState())
    val uiState: StateFlow<PayoutUiState> = _uiState.asStateFlow()

    init {
        fetchWorkers()
    }

    private fun fetchWorkers() {
        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        viewModelScope.launch {
            workerDao.getAllWorkers(userId).collect { workers ->
                _uiState.update { it.copy(workers = workers) }
            }
        }
    }

    fun selectWorker(workerId: Int) {
        _uiState.update { it.copy(selectedWorkerId = workerId, isLoading = true) }
        viewModelScope.launch {
            payoutDao.getPayoutsForWorker(workerId).collect { payouts ->
                _uiState.update { it.copy(payouts = payouts, isLoading = false) }
            }
        }
    }

    fun recordPayout(workerId: Int, amount: Int, description: String) {
        viewModelScope.launch {
            payoutDao.addPayout(
                PayoutEntity(
                    workerId = workerId,
                    amount = amount,
                    date = System.currentTimeMillis(),
                    description = description
                )
            )
        }
    }
}
