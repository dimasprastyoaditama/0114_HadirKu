package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class AssignmentSubmissionDto(
    val id: Int = 0,
    @SerializedName("mahasiswa_id") val mahasiswaId: Int = 0,
    @SerializedName("nama_lengkap") val namaLengkap: String? = null,
    @SerializedName("nim_nidn") val nimNidn: String? = null,
    @SerializedName("tautan_jawaban") val tautanJawaban: String = "",
    val catatan: String? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    val nilai: Double? = null
)

data class AssignmentDto(
    val id: Int,
    @SerializedName("course_id") val courseId: Int,
    val judul: String,
    val deskripsi: String? = null,
    val deadline: String,
    @SerializedName("is_past_deadline") val isPastDeadline: Boolean = false,
    @SerializedName("total_dikumpulkan") val totalDikumpulkan: Int = 0,
    @SerializedName("my_submission") val mySubmission: AssignmentSubmissionDto? = null,
    val submissions: List<AssignmentSubmissionDto>? = null
)

data class AssignmentRequest(
    val judul: String,
    val deskripsi: String? = null,
    val deadline: String // format: YYYY-MM-DD HH:mm:ss
)

data class SubmitAssignmentRequest(
    @SerializedName("tautan_jawaban") val tautanJawaban: String,
    val catatan: String? = null
)

data class AssignmentListResponse(
    val data: List<AssignmentDto>
)

data class AssignmentDetailResponse(
    val data: AssignmentDto
)