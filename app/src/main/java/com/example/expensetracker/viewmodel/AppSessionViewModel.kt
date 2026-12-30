package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.SessionPreferences
import com.example.expensetracker.models.UserSettings
import com.example.expensetracker.repository.SpendWiseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val resetCodeHint: String? = null
)

class AppSessionViewModel(
    private val repository: SpendWiseRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionPreferences> = repository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionPreferences()
        )

    val userSettings: StateFlow<UserSettings> = repository.userSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    suspend fun resolveStartRoute(): String {
        repository.ensureSeeded()
        val current = repository.sessionFlow.first()
        return when {
            !current.hasCompletedOnboarding -> "onboarding"
            current.isLoggedIn && current.rememberMe -> "home"
            else -> "login"
        }
    }

    fun clearAuthMessages() {
        _authUiState.value = _authUiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.completeOnboarding()
            onDone()
        }
    }

    fun login(email: String, password: String, rememberMe: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = repository.login(email, password, rememberMe)
            result.fold(
                onSuccess = {
                    _authUiState.value = AuthUiState()
                    onSuccess()
                },
                onFailure = { error ->
                    _authUiState.value = AuthUiState(
                        errorMessage = error.message ?: "Login failed"
                    )
                }
            )
        }
    }

    fun register(fullName: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = repository.register(fullName, email, password)
            result.fold(
                onSuccess = {
                    _authUiState.value = AuthUiState()
                    onSuccess()
                },
                onFailure = { error ->
                    _authUiState.value = AuthUiState(
                        errorMessage = error.message ?: "Registration failed"
                    )
                }
            )
        }
    }

    fun requestPasswordReset(email: String, onVerified: (String, String) -> Unit) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = repository.checkAccountExists(email)
            result.fold(
                onSuccess = { verifiedEmail ->
                    val code = (100000..999999).random().toString()
                    _authUiState.value = AuthUiState(
                        infoMessage = "Verification code generated for $verifiedEmail",
                        resetCodeHint = code
                    )
                    onVerified(verifiedEmail, code)
                },
                onFailure = { error ->
                    _authUiState.value = AuthUiState(
                        errorMessage = error.message ?: "Email lookup failed"
                    )
                }
            )
        }
    }

    fun resetPassword(email: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = repository.resetPassword(email, newPassword)
            result.fold(
                onSuccess = {
                    _authUiState.value = AuthUiState(
                        infoMessage = "Password updated successfully. You can now sign in."
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    _authUiState.value = AuthUiState(
                        errorMessage = error.message ?: "Could not reset password"
                    )
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }
}
