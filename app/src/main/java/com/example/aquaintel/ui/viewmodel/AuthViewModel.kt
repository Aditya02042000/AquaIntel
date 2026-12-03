package com.example.aquaintel.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aquaintel.data.model.User
import com.example.aquaintel.data.remote.FirebaseUtils
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow(User())
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun loadCurrentUser() {
        val fbUser = auth.currentUser
        if (fbUser != null) {
            FirebaseUtils.getUser { loaded ->
                if (loaded != null) {
                    _currentUser.value = loaded
                } else {
                    _currentUser.value = User(
                        uid = fbUser.uid,
                        name = fbUser.displayName ?: "User",
                        email = fbUser.email ?: ""
                    )
                }
            }
        }
    }

    fun setUser(user: User) {
        _currentUser.value = user
    }

    fun loginGuest(onSuccess: () -> Unit) {
        _currentUser.value = User(
            uid = "guest_123",
            name = "Alex Rivera",
            email = "demo@aquaintel.org",
            organization = "Water Quality Board",
            location = "Central Region",
            isPro = true
        )
        onSuccess()
    }

    fun updateUserProfile(updatedUser: User, onComplete: () -> Unit = {}) {
        _currentUser.value = updatedUser
        FirebaseUtils.saveUser(updatedUser) {
            onComplete()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        auth.signOut()
        _currentUser.value = User()
        onSuccess()
    }
}
