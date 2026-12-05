package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class AttendanceItemDto(
    @SerializedName("mahasiswa_id") val mahasiswaId: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("nim_nidn") val nimNidn: String,
    val status: String, // HADIR | IZIN | SAKIT | ALPA
    @SerializedName("waktu_absen") val waktuAbsen: String? = null,
    val keterangan: String? = null
)

data class SessionAttendanceResponse(
    val session: ClassSessionDto,
    val data: List<AttendanceItemDto>
)

data class ManualAttendanceRequest(
    @SerializedName("mahasiswa_id") val mahasiswaId: Int,
    val status: String,
    val keterangan: String? = null
)

data class StudentRecapDto(
    @SerializedName("mahasiswa_id") val mahasiswaId: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("nim_nidn") val nimNidn: String,
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alpa: Int,
    @SerializedName("persentase_kehadiran") val persentaseKehadiran: Int
)

data class CourseRecapResponse(
    @SerializedName("total_pertemuan") val totalPertemuan: Int,
    val data: List<StudentRecapDto>
)