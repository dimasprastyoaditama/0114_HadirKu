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
import com.example.aplikasihadirku.view.FormValidation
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
        val emailError = FormValidation.validateAcademicEmail(email)
        if (emailError != null) {
            uiState = uiState.copy(errorMessage = emailError)
            return
        }
        if (password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Kata sandi wajib diisi.")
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
        val idLabel = if (role.equals("DOSEN", ignoreCase = true)) "NIDN" else "NIM"
        val validationError = FormValidation.validatePersonName(namaLengkap)
            ?: FormValidation.validateNimNidn(nimNidn, idLabel)
            ?: FormValidation.validateRequired(prodi, "Program studi")
            ?: FormValidation.validateAcademicEmail(email)
            ?: FormValidation.validatePassword(password, required = true)
        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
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
                    val sessionResult = if (res.accessToken.isNullOrBlank() || res.refreshToken.isNullOrBlank()) {
                        repository.login(request.email, request.password)
                    } else {
                        Result.success(res)
                    }
                    sessionResult
                        .onSuccess { authRes ->
                            repository.getProfile()
                            uiState = uiState.copy(
                                isLoading = false,
                                successMessage = authRes.message ?: res.message ?: "Registrasi berhasil",
                                isAuthSuccess = true
                            )
                        }
                        .onFailure { loginErr ->
                            uiState = uiState.copy(
                                isLoading = false,
                                errorMessage = loginErr.message ?: "Registrasi berhasil, silakan masuk melalui halaman login."
                            )
                        }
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
        val validationError = FormValidation.validatePersonName(namaLengkap)
            ?: FormValidation.validateNimNidn(nimNidn, "NIM/NIDN")
            ?: FormValidation.validateRequired(prodi, "Program studi")
            ?: FormValidation.validatePassword(newPassword.orEmpty(), required = false)
        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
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