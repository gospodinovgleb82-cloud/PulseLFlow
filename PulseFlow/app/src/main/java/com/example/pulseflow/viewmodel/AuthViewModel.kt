package com.example.pulseflow.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pulseflow.data.local.UserEntity
import com.example.pulseflow.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: UserEntity) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    application: Application,
    private val userRepository: UserRepository
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("pulseflow_prefs", Context.MODE_PRIVATE)

    val authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val isLoggedIn = MutableStateFlow(prefs.getBoolean("is_logged_in", false))
    val currentUsername: StateFlow<String> = MutableStateFlow(prefs.getString("username", "") ?: "")

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            authState.value = AuthState.Loading
            userRepository.register(username, email, password).fold(
                onSuccess = { user ->
                    saveSession(user)
                    authState.value = AuthState.Success(user)
                },
                onFailure = { e ->
                    authState.value = AuthState.Error(e.message ?: "Ошибка регистрации")
                }
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authState.value = AuthState.Loading
            userRepository.login(email, password).fold(
                onSuccess = { user ->
                    saveSession(user)
                    authState.value = AuthState.Success(user)
                },
                onFailure = { e ->
                    authState.value = AuthState.Error(e.message ?: "Ошибка входа")
                }
            )
        }
    }

    fun logout() {
        prefs.edit().clear().apply()
        isLoggedIn.value = false
        authState.value = AuthState.Idle
    }

    private fun saveSession(user: UserEntity) {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("username", user.username)
            .putString("email", user.email)
            .apply()
        isLoggedIn.value = true
    }
}

class AuthViewModelFactory(
    private val application: Application,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(application, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}