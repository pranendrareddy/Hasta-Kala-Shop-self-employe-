package com.hastakalashop.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    var authState by mutableStateOf<AuthState>(AuthState.Idle)
        private set

    val currentUser get() = auth.currentUser

    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        authState = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                db.collection("users").document(auth.currentUser!!.uid).get()
                    .addOnSuccessListener { document ->
                        val disabled = document.getBoolean("disabled") ?: false
                        if (disabled) {
                            auth.signOut()
                            authState = AuthState.Error("Your account has been disabled by the administrator.")
                        } else {
                            var role = document.getString("role") ?: "customer"
                            
                            // Explicitly check for admin email as requested
                            if (email.lowercase() == "admin@gmail.com" || email.lowercase().contains("admin")) {
                                if (role != "admin") {
                                    role = "admin"
                                    db.collection("users").document(auth.currentUser!!.uid).update("role", "admin")
                                }
                            }
                            
                            authState = AuthState.Success
                            onSuccess(role)
                        }
                    }
                    .addOnFailureListener { e ->
                        authState = AuthState.Error("Failed to fetch user role: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                val errorMsg = e.message ?: "Login failed"
                if (errorMsg.contains("There is no user record") || 
                    errorMsg.contains("incorrect") || 
                    errorMsg.contains("malformed") || 
                    errorMsg.contains("expired") ||
                    errorMsg.contains("invalid-credential")) {
                    authState = AuthState.Error("Invalid credentials or account not found. Please Sign Up if you haven't already.")
                } else {
                    authState = AuthState.Error(errorMsg)
                }
            }
    }

    fun signup(name: String, email: String, password: String, onSuccess: (String) -> Unit) {
        authState = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    val role = if (email.lowercase().contains("admin") || email == "yourmail@gmail.com") "admin" else "artisan"
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "name" to name,
                        "email" to email,
                        "role" to role,
                        "disabled" to false
                    )
                    db.collection("users").document(user.uid).set(userData)
                        .addOnSuccessListener {
                            auth.signOut()
                            authState = AuthState.Success
                            onSuccess(role)
                        }
                        .addOnFailureListener { e ->
                            authState = AuthState.Error("Failed to store user data: ${e.message}")
                        }
                } else {
                    authState = AuthState.Error("Failed to create user")
                }
            }
            .addOnFailureListener { e ->
                authState = AuthState.Error(e.message ?: "Signup failed")
            }
    }

    fun fetchUserRole(onResult: (String?) -> Unit) {
        val user = auth.currentUser
        if (user != null) {
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    var role = document.getString("role")
                    val email = user.email ?: ""
                    if (email.lowercase().contains("admin") || email == "yourmail@gmail.com") {
                        role = "admin"
                    }
                    onResult(role)
                }
                .addOnFailureListener {
                    onResult(null)
                }
        } else {
            onResult(null)
        }
    }

    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, "Password reset email sent")
                } else {
                    onResult(false, task.exception?.message ?: "Failed to send reset email")
                }
            }
    }

    fun logout() {
        auth.signOut()
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
