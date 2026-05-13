package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val name: String = "",
    val email: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(ProfileState())
    val uiState: StateFlow<ProfileState> = _uiState

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val user = auth.currentUser
        if (user != null) {
            _uiState.value = _uiState.value.copy(isLoading = true, email = user.email ?: "")
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    val name = document.getString("name") ?: "Artisan"
                    _uiState.value = _uiState.value.copy(
                        name = name,
                        isLoading = false
                    )
                }
                .addOnFailureListener { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to fetch profile data"
                    )
                }
        } else {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = "User not logged in"
            )
        }
    }

    fun logout() {
        auth.signOut()
    }
}
