package com.example.aplikasihadirku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasihadirku.model.AssignmentDto
import com.example.aplikasihadirku.model.AssignmentRequest
import com.example.aplikasihadirku.model.SubmitAssignmentRequest
import com.example.aplikasihadirku.repositori.HadirKuRepository
import com.example.aplikasihadirku.view.FormValidation
import kotlinx.coroutines.launch

data class AssignmentUiState(
    val isLoading: Boolean = false,
    val assignments: List<AssignmentDto> = emptyList(),
    val selectedAssignment: AssignmentDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AssignmentViewModel(
    private val repository: HadirKuRepository
) : ViewModel() {

    var uiState by mutableStateOf(AssignmentUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadAssignments(courseId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getAssignments(courseId)
                .onSuccess { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        assignments = list
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat daftar tugas"
                    )
                }
        }
    }

    fun loadAssignmentDetail(assignmentId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getAssignmentDetail(assignmentId)
                .onSuccess { detail ->
                    uiState = uiState.copy(
                        isLoading = false,
                        selectedAssignment = detail
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat detail tugas"
                    )
                }
        }
    }

    private fun validateAssignmentInput(
        judul: String,
        waktuBuka: String,
        deadlineAt: String
    ): String? {
        FormValidation.validateRequired(judul, "Judul tugas")?.let { return it }
        FormValidation.validateDateTimeYyyyMmDdHhMmSs(waktuBuka, "Waktu buka")?.let { return it }
        FormValidation.validateDateTimeYyyyMmDdHhMmSs(deadlineAt, "Tenggat waktu")?.let { return it }
        FormValidation.validateDateTimeRange(waktuBuka, deadlineAt)?.let { return it }
        return null
    }

    fun createAssignment(
        courseId: Int,
        judul: String,
        instruksi: String?,
        waktuBuka: String,
        deadlineAt: String,
        onSuccess: () -> Unit = {}
    ) {
        val validationError = validateAssignmentInput(judul, waktuBuka, deadlineAt)
        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = AssignmentRequest(
                judul = judul.trim(),
                instruksi = instruksi?.trim()?.takeIf { it.isNotBlank() },
                waktuBuka = waktuBuka.trim(),
                deadlineAt = deadlineAt.trim()
            )
            repository.createAssignment(courseId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadAssignments(courseId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal membuat tugas baru"
                    )
                }
        }
    }

    fun updateAssignment(
        courseId: Int,
        assignmentId: Int,
        judul: String,
        instruksi: String?,
        waktuBuka: String,
        deadlineAt: String,
        onSuccess: () -> Unit = {}
    ) {
        val validationError = validateAssignmentInput(judul, waktuBuka, deadlineAt)
        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = AssignmentRequest(
                judul = judul.trim(),
                instruksi = instruksi?.trim()?.takeIf { it.isNotBlank() },
                waktuBuka = waktuBuka.trim(),
                deadlineAt = deadlineAt.trim()
            )
            repository.updateAssignment(assignmentId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadAssignments(courseId)
                    loadAssignmentDetail(assignmentId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui tugas"
                    )
                }
        }
    }

    fun deleteAssignment(courseId: Int, assignmentId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.deleteAssignment(assignmentId)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadAssignments(courseId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menghapus tugas"
                    )
                }
        }
    }

    fun submitAssignment(
        assignmentId: Int,
        berkasAtauTautan: String,
        catatanMhs: String?,
        onSuccess: () -> Unit = {}
    ) {
        val linkError = FormValidation.validateSubmissionLink(berkasAtauTautan)
        if (linkError != null) {
            uiState = uiState.copy(errorMessage = linkError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = SubmitAssignmentRequest(
                berkasAtauTautan = berkasAtauTautan.trim(),
                catatanMhs = catatanMhs?.trim()?.takeIf { it.isNotBlank() }
            )
            repository.submitAssignment(assignmentId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadAssignmentDetail(assignmentId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal mengumpulkan tugas"
                    )
                }
        }
    }
}