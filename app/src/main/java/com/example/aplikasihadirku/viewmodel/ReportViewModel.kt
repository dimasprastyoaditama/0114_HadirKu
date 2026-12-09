package com.example.aplikasihadirku.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasihadirku.local.LocalReportHelper
import com.example.aplikasihadirku.model.CourseDto
import com.example.aplikasihadirku.model.LocalReportFile
import com.example.aplikasihadirku.model.StudentRecapDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ReportUiState(
    val isExporting: Boolean = false,
    val reports: List<LocalReportFile> = emptyList(),
    val message: String? = null,
    val isError: Boolean = false
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val reportHelper = LocalReportHelper(application.applicationContext)

    var uiState by mutableStateOf(ReportUiState())
        private set

    fun clearMessage() {
        uiState = uiState.copy(message = null, isError = false)
    }

    fun loadSavedReports() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                reportHelper.getSavedReports()
            }
            uiState = uiState.copy(reports = list)
        }
    }

    fun exportRecap(
        course: CourseDto,
        totalPertemuan: Int,
        recapList: List<StudentRecapDto>,
        format: String
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isExporting = true, message = null, isError = false)
            val result = withContext(Dispatchers.IO) {
                reportHelper.exportCourseRecap(course, totalPertemuan, recapList, format)
            }
            result
                .onSuccess { saved ->
                    val updated = withContext(Dispatchers.IO) { reportHelper.getSavedReports() }
                    uiState = uiState.copy(
                        isExporting = false,
                        reports = updated,
                        message = "Laporan berhasil disimpan ke Downloads/HadirKu_Reports (${saved.fileName})",
                        isError = false
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isExporting = false,
                        message = err.message ?: "Gagal mengekspor laporan",
                        isError = true
                    )
                }
        }
    }

    fun deleteReport(report: LocalReportFile) {
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) {
                reportHelper.deleteReport(report)
            }
            val updated = withContext(Dispatchers.IO) { reportHelper.getSavedReports() }
            uiState = uiState.copy(
                reports = updated,
                message = if (deleted) "Berkas laporan dihapus." else "Gagal menghapus berkas laporan.",
                isError = !deleted
            )
        }
    }

    fun getOpenIntent(report: LocalReportFile) = reportHelper.openReportIntent(report)
}