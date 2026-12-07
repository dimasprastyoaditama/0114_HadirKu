package com.example.aplikasihadirku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasihadirku.model.CourseDto
import com.example.aplikasihadirku.model.CourseRequest
import com.example.aplikasihadirku.repositori.HadirKuRepository
import kotlinx.coroutines.launch

data class CourseUiState(
    val isLoading: Boolean = false,
    val courses: List<CourseDto> = emptyList(),
    val selectedCourse: CourseDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CourseViewModel(
    private val repository: HadirKuRepository
) : ViewModel() {

    var uiState by mutableStateOf(CourseUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadCourses() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getCourses()
                .onSuccess { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        courses = list
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat daftar mata kuliah"
                    )
                }
        }
    }

    fun loadCourseDetail(courseId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getCourseDetail(courseId)
                .onSuccess { detail ->
                    uiState = uiState.copy(
                        isLoading = false,
                        selectedCourse = detail
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat detail mata kuliah"
                    )
                }
        }
    }

    fun createCourse(
        kodeMk: String,
        namaMk: String,
        sks: Int,
        semester: String,
        ruang: String?,
        jadwalHariJam: String?,
        onSuccess: () -> Unit = {}
    ) {
        if (kodeMk.isBlank() || namaMk.isBlank() || semester.isBlank()) {
            uiState = uiState.copy(errorMessage = "Kode MK, Nama MK, dan Semester wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = CourseRequest(
                kodeMk = kodeMk.trim(),
                namaMk = namaMk.trim(),
                sks = sks,
                semester = semester.trim(),
                ruang = ruang?.trim()?.takeIf { it.isNotBlank() },
                jadwalHariJam = jadwalHariJam?.trim()?.takeIf { it.isNotBlank() }
            )
            repository.createCourse(request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadCourses()
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menambahkan mata kuliah"
                    )
                }
        }
    }

    fun updateCourse(
        courseId: Int,
        kodeMk: String,
        namaMk: String,
        sks: Int,
        semester: String,
        ruang: String?,
        jadwalHariJam: String?,
        onSuccess: () -> Unit = {}
    ) {
        if (kodeMk.isBlank() || namaMk.isBlank() || semester.isBlank()) {
            uiState = uiState.copy(errorMessage = "Kode MK, Nama MK, dan Semester wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = CourseRequest(
                kodeMk = kodeMk.trim(),
                namaMk = namaMk.trim(),
                sks = sks,
                semester = semester.trim(),
                ruang = ruang?.trim()?.takeIf { it.isNotBlank() },
                jadwalHariJam = jadwalHariJam?.trim()?.takeIf { it.isNotBlank() }
            )
            repository.updateCourse(courseId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadCourses()
                    loadCourseDetail(courseId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui mata kuliah"
                    )
                }
        }
    }

    fun deleteCourse(courseId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.deleteCourse(courseId)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadCourses()
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menghapus mata kuliah"
                    )
                }
        }
    }

    fun enrollStudent(courseId: Int, identifier: String) {
        if (identifier.isBlank()) {
            uiState = uiState.copy(errorMessage = "NIM atau email mahasiswa wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.enrollStudent(courseId, identifier.trim())
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadCourseDetail(courseId)
                    loadCourses()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal mendaftarkan mahasiswa"
                    )
                }
        }
    }

    fun removeEnrollment(courseId: Int, mahasiswaId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.removeEnrollment(courseId, mahasiswaId)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadCourseDetail(courseId)
                    loadCourses()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal mengeluarkan mahasiswa dari kelas"
                    )
                }
        }
    }
}