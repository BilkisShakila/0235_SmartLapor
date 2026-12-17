package com.example.smartlapor.ui.viewmodel

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartlapor.R
import com.example.smartlapor.data.repository.SmartLaporRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

// Representasi kondisi layar autentikasi (Loading, Berhasil, Role, atau Pesan Error)
data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val userRole: String? = null,
    val errorMessage: String? = null,
    @StringRes val errorMessageRes: Int? = null,
    val errorArg: String? = null
)

class AuthViewModel(
    private val repository: SmartLaporRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Fungsi Login + Validasi Input (SRS REQ-AUTH-02 & REQ-AUTH-05)
    fun login(email: String, password: String) {
        val cleanEmail = email.trim()

        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.value = AuthUiState(errorMessageRes = R.string.error_auth_login_empty)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.value = AuthUiState(errorMessageRes = R.string.error_auth_email_invalid)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.login(cleanEmail, password)
                if (response.isSuccessful && response.body() != null) {
                    val role = response.body()!!.user.role
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isSuccess = true,
                        userRole = role
                    )
                } else {
                    val serverMsg = parseErrorMessage(response.errorBody()?.string())
                    _uiState.value = if (serverMsg != null) {
                        AuthUiState(isLoading = false, errorMessage = serverMsg)
                    } else {
                        AuthUiState(isLoading = false, errorMessageRes = R.string.error_auth_login_failed)
                    }
                }
            } catch (e: IOException) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessageRes = R.string.error_network_connection
                )
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.value = if (reason != null) {
                    AuthUiState(
                        isLoading = false,
                        errorMessageRes = R.string.error_generic_with_reason,
                        errorArg = reason
                    )
                } else {
                    AuthUiState(
                        isLoading = false,
                        errorMessageRes = R.string.error_unknown
                    )
                }
            }
        }
    }

    // Fungsi Register + Kebijakan Kata Sandi SRS Bab 5.3 (Minimal 8 karakter huruf & angka)
    fun register(name: String, email: String, password: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.value = AuthUiState(errorMessageRes = R.string.error_auth_register_empty)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.value = AuthUiState(errorMessageRes = R.string.error_auth_email_invalid)
            return
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (password.length < 8 || !hasLetter || !hasDigit) {
            _uiState.value = AuthUiState(errorMessageRes = R.string.error_auth_password_rule)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.register(cleanName, cleanEmail, password)
                if (response.isSuccessful && response.body() != null) {
                    val role = response.body()!!.user.role
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isSuccess = true,
                        userRole = role
                    )
                } else {
                    val serverMsg = parseErrorMessage(response.errorBody()?.string())
                    _uiState.value = if (serverMsg != null) {
                        AuthUiState(isLoading = false, errorMessage = serverMsg)
                    } else {
                        AuthUiState(isLoading = false, errorMessageRes = R.string.error_auth_register_failed)
                    }
                }
            } catch (e: IOException) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessageRes = R.string.error_network_connection
                )
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.value = if (reason != null) {
                    AuthUiState(
                        isLoading = false,
                        errorMessageRes = R.string.error_generic_with_reason,
                        errorArg = reason
                    )
                } else {
                    AuthUiState(
                        isLoading = false,
                        errorMessageRes = R.string.error_unknown
                    )
                }
            }
        }
    }

    // Fungsi Logout (SRS REQ-AUTH-06)
    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
            onLoggedOut()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            errorMessageRes = null,
            errorArg = null
        )
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val json = JSONObject(errorBody)
            json.optString("message").takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }
}

// Factory agar AuthViewModel bisa menerima parameter SmartLaporRepository di Compose
class AuthViewModelFactory(
    private val repository: SmartLaporRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}