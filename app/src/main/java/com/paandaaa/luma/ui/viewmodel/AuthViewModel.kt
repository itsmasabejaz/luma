package com.paandaaa.luma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paandaaa.luma.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    object Authenticated : AuthState
    data class Error(val message: String) : AuthState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _currentUser = MutableStateFlow<String?>(null)
    val currentUser: StateFlow<String?> = _currentUser.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            _currentUser.value = user
            if (user != null) {
                _state.value = AuthState.Authenticated
            } else {
                _state.value = AuthState.Idle
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            val result = authRepository.login(username, password)
            if (result.isSuccess) {
                _currentUser.value = username
                _state.value = AuthState.Authenticated
            } else {
                _state.value = AuthState.Error(result.exceptionOrNull()?.localizedMessage ?: "Login failed")
            }
        }
    }

    fun register(username: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            val result = authRepository.register(username, password)
            if (result.isSuccess) {
                _currentUser.value = username
                _state.value = AuthState.Authenticated
            } else {
                _state.value = AuthState.Error(result.exceptionOrNull()?.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _currentUser.value = null
            _state.value = AuthState.Idle
        }
    }

    fun clearError() {
        _state.value = AuthState.Idle
    }
}
