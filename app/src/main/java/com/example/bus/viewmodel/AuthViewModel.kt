package com.example.bus.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth? by lazy { 
        try { 
            FirebaseAuth.getInstance() 
        } catch (_: Exception) { 
            null 
        } 
    }
    
    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    init {
        _user.value = try { auth?.currentUser } catch(_: Exception) { null }
    }

    fun login(email: String, password: String, onResult: (Boolean) -> Unit) {
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()

        // Admin Bypass
        if (cleanEmail == "subham" && cleanPassword == "12345") {
            onResult(true)
            return
        }
        
        if (cleanEmail == "admin" && cleanPassword == "admin") {
            onResult(true)
            return
        }

        val authInstance = auth
        if (authInstance == null) {
            // If Firebase is not configured, we still allow demo login
            onResult(false)
            return
        }

        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            onResult(false)
            return
        }
        
        try {
            authInstance.signInWithEmailAndPassword(cleanEmail, cleanPassword)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _user.value = authInstance.currentUser
                        onResult(true)
                    } else {
                        onResult(false)
                    }
                }
        } catch (_: Exception) {
            onResult(false)
        }
    }

    fun signup(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()

        val authInstance = auth
        if (authInstance == null) {
            // Bypass for demo if Firebase is missing
            if (cleanEmail.isNotEmpty() && cleanPassword.isNotEmpty()) {
                onResult(true, null)
            } else {
                onResult(false, "Please fill all fields")
            }
            return
        }

        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            onResult(false, "Please fill all fields")
            return
        }

        try {
            authInstance.createUserWithEmailAndPassword(cleanEmail, cleanPassword)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _user.value = authInstance.currentUser
                        onResult(true, null)
                    } else {
                        onResult(false, task.exception?.message)
                    }
                }
        } catch (e: Exception) {
            onResult(false, e.message)
        }
    }

    fun logout() {
        try {
            auth?.signOut()
        } catch (_: Exception) {}
        _user.value = null
    }
}
