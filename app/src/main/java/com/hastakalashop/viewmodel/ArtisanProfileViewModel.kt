package com.hastakalashop.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class ArtisanProfileState(
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isLoading: Boolean = true,
    val isUploading: Boolean = false,
    val error: String? = null
)

class ArtisanProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _uiState = MutableStateFlow(ArtisanProfileState())
    val uiState: StateFlow<ArtisanProfileState> = _uiState

    init {
        loadProfile()
    }

    private fun loadProfile() {
        val user = auth.currentUser
        if (user != null) {
            _uiState.value = _uiState.value.copy(isLoading = true, email = user.email ?: "")
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    val name = document.getString("name") ?: "Artisan"
                    val photoUrl = document.getString("photoUrl") ?: ""
                    _uiState.value = _uiState.value.copy(
                        name = name,
                        photoUrl = photoUrl,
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

    fun uploadProfilePhoto(uri: Uri) {
        val user = auth.currentUser ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true)
            try {
                val ref = storage.reference.child("profile_photos/${user.uid}/${UUID.randomUUID()}.jpg")
                ref.putFile(uri).await()
                val downloadUrl = ref.downloadUrl.await().toString()
                
                // Update Firestore
                db.collection("users").document(user.uid)
                    .update("photoUrl", downloadUrl).await()
                
                _uiState.value = _uiState.value.copy(
                    photoUrl = downloadUrl,
                    isUploading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    error = "Failed to upload photo: ${e.message}"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
