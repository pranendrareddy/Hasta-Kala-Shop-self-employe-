package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hastakalashop.data.WorkerDao
import com.hastakalashop.data.WorkerEntity
import com.hastakalashop.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkerLoginState(
    val workers: List<WorkerEntity> = emptyList(),
    val selectedWorker: WorkerEntity? = null,
    val pinInput: String = "",
    val error: String? = null,
    val isSettingUpFirstWorker: Boolean = false,
    val newWorkerName: String = "",
    val newWorkerPin: String = ""
)

class WorkerLoginViewModel(private val workerDao: WorkerDao) : ViewModel() {
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _formState = MutableStateFlow(WorkerLoginState())
    private val rawWorkers = if (userId.isNotEmpty()) workerDao.getAllWorkers(userId) else kotlinx.coroutines.flow.emptyFlow()

    val uiState: StateFlow<WorkerLoginState> = combine(_formState, rawWorkers) { form, workers ->
        form.copy(
            workers = workers,
            isSettingUpFirstWorker = workers.isEmpty() && form.selectedWorker == null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkerLoginState(isSettingUpFirstWorker = true)
    )

    fun selectWorker(worker: WorkerEntity?) {
        _formState.update { it.copy(selectedWorker = worker, pinInput = "", error = null) }
    }

    fun updatePinInput(pin: String) {
        if (pin.length <= 4) {
            _formState.update { it.copy(pinInput = pin, error = null) }
        }
    }

    fun verifyPin(onSuccess: () -> Unit) {
        val state = _formState.value
        val worker = state.selectedWorker ?: return

        if (state.pinInput == worker.pin) {
            SessionManager.currentWorkerName = worker.name
            onSuccess()
        } else {
            _formState.update { it.copy(error = "Incorrect PIN", pinInput = "") }
        }
    }

    fun updateNewWorkerName(name: String) {
        _formState.update { it.copy(newWorkerName = name) }
    }

    fun updateNewWorkerPin(pin: String) {
        if (pin.length <= 4) {
            _formState.update { it.copy(newWorkerPin = pin) }
        }
    }

    fun createFirstWorker() {
        val state = _formState.value
        if (state.newWorkerName.isNotBlank() && state.newWorkerPin.length == 4) {
            viewModelScope.launch {
                val newWorker = WorkerEntity(
                    name = state.newWorkerName.trim(),
                    pin = state.newWorkerPin,
                    userId = userId
                )
                workerDao.insertWorker(newWorker)
                _formState.update { it.copy(newWorkerName = "", newWorkerPin = "") }
            }
        }
    }
}

class WorkerLoginViewModelFactory(private val workerDao: WorkerDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkerLoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkerLoginViewModel(workerDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
