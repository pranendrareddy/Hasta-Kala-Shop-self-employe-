package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hastakalashop.data.ExpenseDao
import com.hastakalashop.data.ExpenseEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseTrackerState(
    val expenseName: String = "",
    val expenseAmount: String = "",
    val expenses: List<ExpenseEntity> = emptyList(),
    val totalExpenses: Int = 0
)

class ExpenseTrackerViewModel(private val expenseDao: ExpenseDao) : ViewModel() {
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _formState = MutableStateFlow(ExpenseTrackerState())
    
    private val rawExpenses = if (userId.isNotEmpty()) expenseDao.getAllExpenses(userId) else kotlinx.coroutines.flow.emptyFlow()

    val uiState: StateFlow<ExpenseTrackerState> = combine(_formState, rawExpenses) { form, expensesList ->
        form.copy(
            expenses = expensesList,
            totalExpenses = expensesList.sumOf { it.amount }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExpenseTrackerState()
    )

    fun updateExpenseName(name: String) {
        _formState.update { it.copy(expenseName = name) }
    }

    fun updateExpenseAmount(amount: String) {
        _formState.update { it.copy(expenseAmount = amount) }
    }

    fun saveExpense() {
        val name = _formState.value.expenseName.trim()
        val amount = _formState.value.expenseAmount.toIntOrNull() ?: 0

        if (name.isNotEmpty() && amount > 0) {
            viewModelScope.launch {
                val expense = ExpenseEntity(
                    name = name,
                    amount = amount,
                    date = System.currentTimeMillis(),
                    userId = userId
                )
                expenseDao.insertExpense(expense)
                _formState.update { it.copy(expenseName = "", expenseAmount = "") }
            }
        }
    }
}

class ExpenseTrackerViewModelFactory(private val expenseDao: ExpenseDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseTrackerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseTrackerViewModel(expenseDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
