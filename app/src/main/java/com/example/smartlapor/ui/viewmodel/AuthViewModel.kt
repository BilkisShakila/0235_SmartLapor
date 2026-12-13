package com.example.smartlapor.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
    val errorMessage: String? = null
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
            _uiState.value = AuthUiState(errorMessage = "Email dan kata sandi wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.value = AuthUiState(errorMessage = "Format alamat email tidak valid")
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
                    val serverMsg = parseErrorMessage(
                        errorBody = response.errorBody()?.string(),
                        fallback = "Email atau kata sandi salah"
                    )
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = serverMsg
                    )
                }
            } catch (e: IOException) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server. Pastikan backend berjalan dan internet aktif."
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Terjadi kesalahan: ${e.localizedMessage ?: "Tidak diketahui"}"
                )
            }
        }
    }

    // Fungsi Register + Kebijakan Kata Sandi SRS Bab 5.3 (Minimal 8 karakter huruf & angka)
    fun register(name: String, email: String, password: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.value = AuthUiState(errorMessage = "Nama, email, dan kata sandi wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.value = AuthUiState(errorMessage = "Format alamat email tidak valid")
            return
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (password.length < 8 || !hasLetter || !hasDigit) {
            _uiState.value = AuthUiState(
                errorMessage = "Kata sandi minimal 8 karakter dengan kombinasi huruf dan angka"
            )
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
                    val serverMsg = parseErrorMessage(
                        errorBody = response.errorBody()?.string(),
                        fallback = "Email sudah terdaftar atau data tidak valid"
                    )
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = serverMsg
                    )
                }
            } catch (e: IOException) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server. Pastikan backend berjalan dan internet aktif."
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Terjadi kesalahan: ${e.localizedMessage ?: "Tidak diketahui"}"
                )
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
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(errorBody)
            json.optString("message").ifBlank { fallback }
        } catch (e: Exception) {
            fallback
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