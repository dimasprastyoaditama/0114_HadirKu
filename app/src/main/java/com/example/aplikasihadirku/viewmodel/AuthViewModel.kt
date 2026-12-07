package com.example.aplikasihadirku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasihadirku.local.UserSession
import com.example.aplikasihadirku.model.RegisterRequest
import com.example.aplikasihadirku.model.UpdateProfileRequest
import com.example.aplikasihadirku.repositori.HadirKuRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthSuccess: Boolean = false
)

class AuthViewModel(
    private val repository: HadirKuRepository
) : ViewModel() {

    val sessionState: StateFlow<UserSession> = repository.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSession()
    )

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(
            errorMessage = null,
            successMessage = null,
            isAuthSuccess = false
        )
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isAuthSuccess = false)
            repository.login(email.trim(), password)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message ?: "Login berhasil",
                        isAuthSuccess = true
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Login gagal"
                    )
                }
        }
    }

    fun register(
        namaLengkap: String,
        email: String,
        nimNidn: String,
        prodi: String,
        role: String,
        password: String
    ) {
        if (namaLengkap.isBlank() || email.isBlank() || nimNidn.isBlank() || prodi.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Semua kolom registrasi wajib diisi")
            return
        }
        if (password.length < 6) {
            uiState = uiState.copy(errorMessage = "Password minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isAuthSuccess = false)
            val request = RegisterRequest(
                namaLengkap = namaLengkap.trim(),
                email = email.trim(),
                nimNidn = nimNidn.trim(),
                prodi = prodi.trim(),
                role = role,
                password = password
            )
            repository.register(request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message ?: "Registrasi berhasil",
                        isAuthSuccess = true
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Registrasi gagal"
                    )
                }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getProfile()
                .onSuccess {
                    uiState = uiState.copy(isLoading = false)
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
        }
    }

    fun updateProfile(
        namaLengkap: String,
        nimNidn: String,
        prodi: String,
        newPassword: String?
    ) {
        if (namaLengkap.isBlank() || nimNidn.isBlank() || prodi.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama lengkap, NIM/NIDN, dan prodi wajib diisi")
            return
        }
        if (!newPassword.isNullOrBlank() && newPassword.length < 6) {
            uiState = uiState.copy(errorMessage = "Password baru minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = UpdateProfileRequest(
                namaLengkap = namaLengkap.trim(),
                nimNidn = nimNidn.trim(),
                prodi = prodi.trim(),
                password = newPassword?.takeIf { it.isNotBlank() }
            )
            repository.updateProfile(request)
                .onSuccess {
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = "Profil berhasil diperbarui"
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui profil"
                    )
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.logout()
            uiState = AuthUiState()
            onLoggedOut()
        }
    }
}