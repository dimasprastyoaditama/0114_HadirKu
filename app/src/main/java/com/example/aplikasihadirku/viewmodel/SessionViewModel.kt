package com.example.aplikasihadirku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasihadirku.model.AttendanceItemDto
import com.example.aplikasihadirku.model.ClassSessionDto
import com.example.aplikasihadirku.model.CourseRecapResponse
import com.example.aplikasihadirku.model.ManualAttendanceRequest
import com.example.aplikasihadirku.model.SessionRequest
import com.example.aplikasihadirku.repositori.HadirKuRepository
import kotlinx.coroutines.launch

data class SessionUiState(
    val isLoading: Boolean = false,
    val sessions: List<ClassSessionDto> = emptyList(),
    val activeSession: ClassSessionDto? = null,
    val attendances: List<AttendanceItemDto> = emptyList(),
    val courseRecap: CourseRecapResponse? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class SessionViewModel(
    private val repository: HadirKuRepository
) : ViewModel() {

    var uiState by mutableStateOf(SessionUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadSessions(courseId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getSessions(courseId)
                .onSuccess { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        sessions = list
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat daftar pertemuan"
                    )
                }
        }
    }

    fun createSession(
        courseId: Int,
        pertemuanKe: Int,
        topik: String,
        hariTanggal: String,
        jamBuka: String,
        jamTutup: String,
        modePresensi: String = "MANDIRI",
        status: String = "OPEN",
        onSuccess: () -> Unit = {}
    ) {
        if (topik.isBlank() || hariTanggal.isBlank() || jamBuka.isBlank() || jamTutup.isBlank()) {
            uiState = uiState.copy(errorMessage = "Topik, tanggal, jam buka, dan jam tutup wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = SessionRequest(
                pertemuanKe = pertemuanKe,
                topik = topik.trim(),
                hariTanggal = hariTanggal.trim(),
                jamBuka = jamBuka.trim(),
                jamTutup = jamTutup.trim(),
                modePresensi = modePresensi,
                status = status
            )
            repository.createSession(courseId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadSessions(courseId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal membuat sesi pertemuan"
                    )
                }
        }
    }

    fun updateSession(
        courseId: Int,
        sessionId: Int,
        pertemuanKe: Int,
        topik: String,
        hariTanggal: String,
        jamBuka: String,
        jamTutup: String,
        modePresensi: String,
        status: String,
        onSuccess: () -> Unit = {}
    ) {
        if (topik.isBlank() || hariTanggal.isBlank() || jamBuka.isBlank() || jamTutup.isBlank()) {
            uiState = uiState.copy(errorMessage = "Topik, tanggal, jam buka, dan jam tutup wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = SessionRequest(
                pertemuanKe = pertemuanKe,
                topik = topik.trim(),
                hariTanggal = hariTanggal.trim(),
                jamBuka = jamBuka.trim(),
                jamTutup = jamTutup.trim(),
                modePresensi = modePresensi,
                status = status
            )
            repository.updateSession(sessionId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadSessions(courseId)
                    loadSessionAttendances(sessionId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui sesi pertemuan"
                    )
                }
        }
    }

    fun deleteSession(courseId: Int, sessionId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.deleteSession(sessionId)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadSessions(courseId)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menghapus sesi pertemuan"
                    )
                }
        }
    }

    fun loadSessionAttendances(sessionId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getSessionAttendances(sessionId)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        activeSession = res.session,
                        attendances = res.data
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat data presensi sesi"
                    )
                }
        }
    }

    fun checkInSelf(courseId: Int, sessionId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            repository.checkInSelf(sessionId)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadSessions(courseId)
                    loadSessionAttendances(sessionId)
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal melakukan presensi mandiri"
                    )
                }
        }
    }

    fun updateManualAttendance(
        sessionId: Int,
        mahasiswaId: Int,
        status: String,
        catatan: String? = null
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = ManualAttendanceRequest(
                mahasiswaId = mahasiswaId,
                status = status,
                catatan = catatan?.trim()?.takeIf { it.isNotBlank() }
            )
            repository.updateManualAttendance(sessionId, request)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = res.message
                    )
                    loadSessionAttendances(sessionId)
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui status presensi"
                    )
                }
        }
    }

    fun loadCourseRecap(courseId: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getCourseRecap(courseId)
                .onSuccess { recap ->
                    uiState = uiState.copy(
                        isLoading = false,
                        courseRecap = recap
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat rekap kehadiran"
                    )
                }
        }
    }
}