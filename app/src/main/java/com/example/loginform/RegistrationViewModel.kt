package com.example.loginform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginform.api.ApiClient
import com.example.loginform.api.RegisterRequest
import com.example.loginform.api.RegisterResponse
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isRegistrationSuccessful: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null
)

class RegistrationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, confirmPasswordError = null, generalError = null) }
    }

    fun onRegisterClick() {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                isLoading = true,
                isRegistrationSuccessful = false,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                generalError = null
            )
        }

        viewModelScope.launch {
            try {
                val response = ApiClient.apiService.register(
                    RegisterRequest(state.email, state.password, state.confirmPassword)
                )

                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isRegistrationSuccessful = true) }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = errorBody?.let {
                        Gson().fromJson(it, RegisterResponse::class.java)
                    }
                    val errors = errorResponse?.errors

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = errors?.get("Email")?.firstOrNull(),
                            passwordError = errors?.get("Password")?.firstOrNull(),
                            confirmPasswordError = errors?.get("ConfirmPassword")?.firstOrNull()
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, generalError = "Ошибка сети: ${e.message}")
                }
            }
        }
    }
}
