package com.example.aplikasihadirku.viewmodel



import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope

import com.example.aplikasihadirku.model.StudentRequest

import com.example.aplikasihadirku.model.UserDto

import com.example.aplikasihadirku.repositori.HadirKuRepository

import kotlinx.coroutines.launch



data class StudentUiState(

    val isLoading: Boolean = false,

    val students: List<UserDto> = emptyList(),

    val searchQuery: String = "",

    val errorMessage: String? = null,

    val successMessage: String? = null

)



class StudentViewModel(

    private val repository: HadirKuRepository

) : ViewModel() {



    var uiState by mutableStateOf(StudentUiState())

        private set



    fun clearMessages() {

        uiState = uiState.copy(errorMessage = null, successMessage = null)

    }



    fun onSearchQueryChange(query: String) {

        uiState = uiState.copy(searchQuery = query)

        loadStudents(query)

    }



    fun loadStudents(search: String? = uiState.searchQuery) {

        viewModelScope.launch {

            uiState = uiState.copy(isLoading = true, errorMessage = null)

            val cleanedQuery = search?.trim()?.takeIf { it.isNotBlank() }

            repository.getStudents(cleanedQuery)

                .onSuccess { list ->

                    uiState = uiState.copy(

                        isLoading = false,

                        students = list

                    )

                }

                .onFailure { err ->

                    uiState = uiState.copy(

                        isLoading = false,

                        errorMessage = err.message ?: "Gagal memuat data mahasiswa"

                    )

                }

        }

    }



    fun createStudent(

        namaLengkap: String,

        email: String,

        nimNidn: String,

        prodi: String,

        password: String,

        onSuccess: () -> Unit = {}

    ) {

        if (namaLengkap.isBlank() || email.isBlank() || nimNidn.isBlank() || prodi.isBlank() || password.isBlank()) {

            uiState = uiState.copy(errorMessage = "Semua kolom data mahasiswa wajib diisi")

            return

        }

        if (password.length < 6) {

            uiState = uiState.copy(errorMessage = "Password awal minimal 6 karakter")

            return

        }



        viewModelScope.launch {

            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)

            val request = StudentRequest(

                namaLengkap = namaLengkap.trim(),

                email = email.trim(),

                nimNidn = nimNidn.trim(),

                prodi = prodi.trim(),

                password = password

            )

            repository.createStudent(request)

                .onSuccess {

                    uiState = uiState.copy(

                        isLoading = false,

                        successMessage = "Data mahasiswa berhasil ditambahkan"

                    )

                    loadStudents()

                    onSuccess()

                }

                .onFailure { err ->

                    uiState = uiState.copy(

                        isLoading = false,

                        errorMessage = err.message ?: "Gagal menambahkan data mahasiswa"

                    )

                }

        }

    }



    fun updateStudent(

        id: Int,

        namaLengkap: String,

        email: String,

        nimNidn: String,

        prodi: String,

        newPassword: String?,

        onSuccess: () -> Unit = {}

    ) {

        if (namaLengkap.isBlank() || email.isBlank() || nimNidn.isBlank() || prodi.isBlank()) {

            uiState = uiState.copy(errorMessage = "Nama lengkap, email, NIM, dan prodi wajib diisi")

            return

        }

        if (!newPassword.isNullOrBlank() && newPassword.length < 6) {

            uiState = uiState.copy(errorMessage = "Password baru minimal 6 karakter")

            return

        }



        viewModelScope.launch {

            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)

            val request = StudentRequest(

                namaLengkap = namaLengkap.trim(),

                email = email.trim(),

                nimNidn = nimNidn.trim(),

                prodi = prodi.trim(),

                password = newPassword?.takeIf { it.isNotBlank() }

            )

            repository.updateStudent(id, request)

                .onSuccess {

                    uiState = uiState.copy(

                        isLoading = false,

                        successMessage = "Data mahasiswa berhasil diperbarui"

                    )

                    loadStudents()

                    onSuccess()

                }

                .onFailure { err ->

                    uiState = uiState.copy(

                        isLoading = false,

                        errorMessage = err.message ?: "Gagal memperbarui data mahasiswa"

                    )

                }

        }

    }



    fun deleteStudent(id: Int, onSuccess: () -> Unit = {}) {

        viewModelScope.launch {

            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)

            repository.deleteStudent(id)

                .onSuccess { res ->

                    uiState = uiState.copy(

                        isLoading = false,

                        successMessage = res.message

                    )

                    loadStudents()

                    onSuccess()

                }

                .onFailure { err ->

                    uiState = uiState.copy(

                        isLoading = false,

                        errorMessage = err.message ?: "Gagal menghapus data mahasiswa"

                    )

                }

        }

    }

}