package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.hastakalashop.model.Review
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ReviewState(
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val submitSuccess: Boolean = false
)

class ReviewViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val _uiState = MutableStateFlow(ReviewState())
    val uiState: StateFlow<ReviewState> = _uiState.asStateFlow()

    fun submitReview(productName: String, rating: Int, feedback: String, customerName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, submitSuccess = false) }
            try {
                // Find product document by name
                val querySnapshot = db.collection("products")
                    .whereEqualTo("productName", productName)
                    .get()
                    .await()
                
                val productId = if (querySnapshot.isEmpty) {
                    // Create a placeholder product doc if it doesn't exist
                    val newDocRef = db.collection("products").document()
                    newDocRef.set(mapOf("productName" to productName)).await()
                    newDocRef.id
                } else {
                    querySnapshot.documents.first().id
                }

                val reviewRef = db.collection("products").document(productId).collection("reviews").document()
                val review = Review(
                    id = reviewRef.id,
                    rating = rating,
                    feedback = feedback,
                    customerName = customerName
                )
                
                reviewRef.set(review).await()
                
                _uiState.update { it.copy(isLoading = false, submitSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to submit review") }
            }
        }
    }

    fun fetchReviews(productName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val querySnapshot = db.collection("products")
                    .whereEqualTo("productName", productName)
                    .get()
                    .await()
                
                if (querySnapshot.isEmpty) {
                    _uiState.update { it.copy(isLoading = false, reviews = emptyList()) }
                    return@launch
                }
                
                val productId = querySnapshot.documents.first().id
                val reviewsSnapshot = db.collection("products").document(productId).collection("reviews")
                    .get()
                    .await()
                    
                val reviews = reviewsSnapshot.documents.mapNotNull { it.toObject(Review::class.java) }
                _uiState.update { it.copy(isLoading = false, reviews = reviews) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to load reviews") }
            }
        }
    }
    
    fun resetSubmitSuccess() {
        _uiState.update { it.copy(submitSuccess = false) }
    }
    
    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
