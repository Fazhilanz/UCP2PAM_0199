package com.example.ternaku.ui.auth

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternaku.data.Resource
import com.example.ternaku.data.local.TokenManager
import com.example.ternaku.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(TokenManager(application))

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)
            uiState = when (val result = repository.login(email.trim(), password)) {
                is Resource.Success -> AuthUiState(success = true)
                is Resource.Error -> AuthUiState(error = result.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            uiState = AuthUiState(error = "Semua kolom wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)

            uiState = when (
                val result = repository.register(
                    username.trim(),
                    email.trim(),
                    password
                )
            ) {
                is Resource.Success -> AuthUiState(success = true)
                is Resource.Error -> AuthUiState(error = result.message)
            }
        }
    }


    fun resetState() {
        uiState = AuthUiState()
    }

    suspend fun hasSession(): Boolean = repository.restoreSession()

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }
}