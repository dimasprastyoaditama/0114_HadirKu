package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class AttendanceItemDto(
    val id: Int = 0,
    @SerializedName("session_id") val sessionId: Int = 0,
    @SerializedName("mahasiswa_id") val mahasiswaId: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("nim_nidn") val nimNidn: String? = null,
    val status: String, // HADIR | IZIN | SAKIT | ALPA
    @SerializedName("waktu_presensi") val waktuPresensi: String? = null,
    val catatan: String? = null,
    @SerializedName("input_by") val inputBy: String? = null
)

data class SessionAttendanceResponse(
    val session: ClassSessionDto,
    val data: List<AttendanceItemDto>
)

data class ManualAttendanceRequest(
    @SerializedName("mahasiswa_id") val mahasiswaId: Int,
    val status: String,
    val catatan: String? = null
)

data class StudentRecapDto(
    @SerializedName("mahasiswa_id") val mahasiswaId: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("nim_nidn") val nimNidn: String? = null,
    val email: String? = null,
    @SerializedName("total_hadir") val hadir: Int,
    @SerializedName("total_izin") val izin: Int,
    @SerializedName("total_sakit") val sakit: Int,
    @SerializedName("total_alpa") val alpa: Int,
    @SerializedName("total_pertemuan") val totalPertemuan: Int = 0,
    @SerializedName("persentase_kehadiran") val persentaseKehadiran: Int
)

data class CourseRecapResponse(
    val course: CourseDto? = null,
    @SerializedName("total_pertemuan") val totalPertemuan: Int,
    val data: List<StudentRecapDto>
)