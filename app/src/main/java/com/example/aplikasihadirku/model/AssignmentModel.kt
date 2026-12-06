package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class AssignmentSubmissionDto(
    val id: Int = 0,
    @SerializedName("mahasiswa_id") val mahasiswaId: Int = 0,
    @SerializedName("nama_lengkap") val namaLengkap: String? = null,
    @SerializedName("nim_nidn") val nimNidn: String? = null,
    @SerializedName("berkas_atau_tautan") val berkasAtauTautan: String = "",
    @SerializedName("catatan_mhs") val catatanMhs: String? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null
)

data class AssignmentDto(
    val id: Int,
    @SerializedName("course_id") val courseId: Int,
    val judul: String,
    val instruksi: String? = null,
    @SerializedName("waktu_buka") val waktuBuka: String,
    @SerializedName("deadline_at") val deadlineAt: String,
    val status: String = "OPEN", // OPEN | CLOSED
    @SerializedName("is_past_deadline") val isPastDeadline: Boolean = false,
    @SerializedName("total_dikumpulkan") val totalDikumpulkan: Int = 0,
    @SerializedName("my_submission") val mySubmission: AssignmentSubmissionDto? = null,
    val submissions: List<AssignmentSubmissionDto>? = null
)

data class AssignmentRequest(
    val judul: String,
    val instruksi: String? = null,
    @SerializedName("waktu_buka") val waktuBuka: String,
    @SerializedName("deadline_at") val deadlineAt: String
)

data class SubmitAssignmentRequest(
    @SerializedName("berkas_atau_tautan") val berkasAtauTautan: String,
    @SerializedName("catatan_mhs") val catatanMhs: String? = null
)

data class AssignmentListResponse(
    val data: List<AssignmentDto>
)

data class AssignmentDetailResponse(
    val data: AssignmentDto
)