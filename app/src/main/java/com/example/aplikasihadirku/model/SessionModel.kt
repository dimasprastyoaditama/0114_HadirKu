package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class ClassSessionDto(
    val id: Int,
    @SerializedName("course_id") val courseId: Int,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    val topik: String,
    val tanggal: String,
    @SerializedName("waktu_mulai") val waktuMulai: String,
    @SerializedName("waktu_selesai") val waktuSelesai: String,
    val status: String, // DIBUKA | DITUTUP
    @SerializedName("my_attendance_status") val myAttendanceStatus: String? = null,
    @SerializedName("total_hadir") val totalHadir: Int = 0
)

data class SessionRequest(
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    val topik: String,
    val tanggal: String,
    @SerializedName("waktu_mulai") val waktuMulai: String,
    @SerializedName("waktu_selesai") val waktuSelesai: String,
    val status: String = "DIBUKA"
)

data class SessionListResponse(
    val data: List<ClassSessionDto>
)