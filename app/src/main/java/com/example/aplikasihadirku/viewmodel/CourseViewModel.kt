package com.example.aplikasihadirku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasihadirku.model.CourseDto
import com.example.aplikasihadirku.model.CourseRequest
import com.example.aplikasihadirku.repositori.HadirKuRepository
import com.example.aplikasihadirku.view.FormValidation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CourseUiState(
    val courses: List<CourseDto> = emptyList(),
    val selectedCourse: CourseDto? = null,
    val searchQuery: String = "",
    val selectedSemester: String = "",
    val isLoadingList: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val actionCompleted: Boolean = false
)

class CourseViewModel(
    private val repository: HadirKuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CourseUiState())
    val uiState: StateFlow<CourseUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSelectedSemester(semester: String) {
        _uiState.update { it.copy(selectedSemester = semester) }
        loadCourses(
            search = _uiState.value.searchQuery.trim().ifBlank { null },
            semester = semester.trim().ifBlank { null }
        )
    }

    fun loadCourses(
        search: String? = _uiState.value.searchQuery.trim().ifBlank { null },
        semester: String? = _uiState.value.selectedSemester.trim().ifBlank { null }
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingList = true, errorMessage = null) }
            repository.getCourses(search = search, semester = semester)
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            courses = list,
                            isLoadingList = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingList = false,
                            errorMessage = err.message ?: "Gagal memuat daftar mata kuliah"
                        )
                    }
                }
        }
    }

    fun loadCourseDetail(courseId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
            repository.getCourseDetail(courseId)
                .onSuccess { detail ->
                    _uiState.update {
                        it.copy(
                            selectedCourse = detail,
                            isLoadingDetail = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            errorMessage = err.message ?: "Gagal memuat detail mata kuliah"
                        )
                    }
                }
        }
    }

    fun saveCourse(
        courseId: Int?,
        kodeMk: String,
        namaMk: String,
        sks: Int,
        semester: String,
        ruang: String,
        jadwalHariJam: String
    ) {
        val cleanKode = kodeMk.trim()
        val cleanNama = namaMk.trim()
        val cleanSemester = semester.trim()

        if (cleanKode.isBlank() || cleanNama.isBlank() || cleanSemester.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Kode MK, nama mata kuliah, dan semester wajib diisi.")
            }
            return
        }

        if (sks !in 1..6) {
            _uiState.update {
                it.copy(errorMessage = "Jumlah SKS harus berupa angka antara 1 sampai 6.")
            }
            return
        }

        val request = CourseRequest(
            kodeMk = cleanKode,
            namaMk = cleanNama,
            sks = sks,
            semester = cleanSemester,
            ruang = ruang.trim().ifBlank { null },
            jadwalHariJam = jadwalHariJam.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null,
                    actionCompleted = false
                )
            }

            val result = if (courseId == null) {
                repository.createCourse(request)
            } else {
                repository.updateCourse(courseId, request)
            }

            result
                .onSuccess { res ->
                    val fallbackMsg = if (courseId == null) {
                        "Mata kuliah berhasil ditambahkan."
                    } else {
                        "Mata kuliah berhasil diperbarui."
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.message.ifBlank { fallbackMsg },
                            actionCompleted = true
                        )
                    }
                    loadCourses()
                    if (courseId != null) {
                        loadCourseDetail(courseId)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menyimpan mata kuliah"
                        )
                    }
                }
        }
    }

    fun deleteCourse(courseId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null,
                    actionCompleted = false
                )
            }
            repository.deleteCourse(courseId)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedCourse = null,
                            successMessage = res.message.ifBlank { "Mata kuliah berhasil dihapus." },
                            actionCompleted = true
                        )
                    }
                    loadCourses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menghapus mata kuliah"
                        )
                    }
                }
        }
    }

    fun enrollStudent(courseId: Int, identifier: String) {
        val cleanIdentifier = identifier.trim()
        val identifierError = FormValidation.validateEnrollIdentifier(cleanIdentifier)
        if (identifierError != null) {
            _uiState.update {
                it.copy(errorMessage = identifierError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            }
            repository.enrollStudent(courseId, cleanIdentifier)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.message.ifBlank { "Mahasiswa berhasil ditambahkan ke kelas." }
                        )
                    }
                    loadCourseDetail(courseId)
                    loadCourses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal mendaftarkan mahasiswa"
                        )
                    }
                }
        }
    }

    fun removeEnrollment(courseId: Int, mahasiswaId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            }
            repository.removeEnrollment(courseId, mahasiswaId)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = res.message.ifBlank { "Mahasiswa berhasil dihapus dari kelas." }
                        )
                    }
                    loadCourseDetail(courseId)
                    loadCourses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menghapus peserta kelas"
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null, actionCompleted = false)
        }
    }
}