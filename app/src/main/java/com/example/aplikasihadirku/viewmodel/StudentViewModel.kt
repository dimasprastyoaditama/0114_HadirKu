package com.example.aplikasihadirku.viewmodel



import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope

import com.example.aplikasihadirku.model.StudentRequest

import com.example.aplikasihadirku.model.UserDto

import com.example.aplikasihadirku.repositori.HadirKuRepository
import com.example.aplikasihadirku.view.FormValidation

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



    private fun validateStudentInput(
        namaLengkap: String,
        email: String,
        nimNidn: String,
        prodi: String,
        password: String?,
        passwordRequired: Boolean
    ): String? {
        return FormValidation.validatePersonName(namaLengkap)
            ?: FormValidation.validateNimNidn(nimNidn, "NIM")
            ?: FormValidation.validateRequired(prodi, "Program studi")
            ?: FormValidation.validateAcademicEmail(email)
            ?: FormValidation.validatePassword(password.orEmpty(), required = passwordRequired)
    }

    fun createStudent(

        namaLengkap: String,

        email: String,

        nimNidn: String,

        prodi: String,

        password: String,

        onSuccess: () -> Unit = {}

    ) {

        val validationError = validateStudentInput(
            namaLengkap = namaLengkap,
            email = email,
            nimNidn = nimNidn,
            prodi = prodi,
            password = password,
            passwordRequired = true
        )

        if (validationError != null) {

            uiState = uiState.copy(errorMessage = validationError)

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

        val validationError = validateStudentInput(
            namaLengkap = namaLengkap,
            email = email,
            nimNidn = nimNidn,
            prodi = prodi,
            password = newPassword,
            passwordRequired = false
        )

        if (validationError != null) {

            uiState = uiState.copy(errorMessage = validationError)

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