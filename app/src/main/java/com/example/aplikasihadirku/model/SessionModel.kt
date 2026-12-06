package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class ClassSessionDto(
    val id: Int,
    @SerializedName("course_id") val courseId: Int,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    val topik: String,
    @SerializedName("hari_tanggal") val hariTanggal: String,
    @SerializedName("jam_buka") val jamBuka: String,
    @SerializedName("jam_tutup") val jamTutup: String,
    @SerializedName("mode_presensi") val modePresensi: String, // MANDIRI | ABSEN_PANGGIL
    val status: String, // OPEN | CLOSED
    @SerializedName("my_attendance_status") val myAttendanceStatus: String? = null,
    @SerializedName("total_hadir") val totalHadir: Int = 0
)

data class SessionRequest(
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    val topik: String,
    @SerializedName("hari_tanggal") val hariTanggal: String,
    @SerializedName("jam_buka") val jamBuka: String,
    @SerializedName("jam_tutup") val jamTutup: String,
    @SerializedName("mode_presensi") val modePresensi: String = "MANDIRI",
    val status: String = "OPEN"
)

data class SessionListResponse(
    val data: List<ClassSessionDto>
)