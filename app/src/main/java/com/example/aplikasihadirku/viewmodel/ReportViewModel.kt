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
    val searchQuery: String = "",
    val previewReport: LocalReportFile? = null,
    val previewContent: String? = null,
    val isLoadingPreview: Boolean = false,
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

    fun updateSearchQuery(query: String) {
        uiState = uiState.copy(searchQuery = query)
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

    fun openPreview(report: LocalReportFile) {
        viewModelScope.launch {
            uiState = uiState.copy(
                previewReport = report,
                previewContent = null,
                isLoadingPreview = true
            )
            val result = withContext(Dispatchers.IO) {
                reportHelper.readReportContent(report)
            }
            result
                .onSuccess { text ->
                    uiState = uiState.copy(
                        previewContent = text,
                        isLoadingPreview = false
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        previewReport = null,
                        previewContent = null,
                        isLoadingPreview = false,
                        message = err.message ?: "Gagal membaca isi berkas laporan.",
                        isError = true
                    )
                }
        }
    }

    fun dismissPreview() {
        uiState = uiState.copy(
            previewReport = null,
            previewContent = null,
            isLoadingPreview = false
        )
    }

    fun renameReport(
        report: LocalReportFile,
        newName: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                reportHelper.renameReport(report, newName)
            }
            result
                .onSuccess { renamed ->
                    val updated = withContext(Dispatchers.IO) { reportHelper.getSavedReports() }
                    val updatedPreview = if (uiState.previewReport?.fileUri == report.fileUri) {
                        renamed
                    } else {
                        uiState.previewReport
                    }
                    uiState = uiState.copy(
                        reports = updated,
                        previewReport = updatedPreview,
                        message = "Nama berkas berhasil diubah menjadi ${renamed.fileName}.",
                        isError = false
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        message = err.message ?: "Gagal mengubah nama berkas laporan.",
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