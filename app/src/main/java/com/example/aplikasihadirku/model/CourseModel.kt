package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class CourseDto(
    val id: Int,
    @SerializedName("dosen_id") val dosenId: Int = 0,
    @SerializedName("kode_mk") val kodeMk: String,
    @SerializedName("nama_mk") val namaMk: String,
    val sks: Int = 2,
    val kelas: String,
    val semester: String,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "2026/2027",
    val deskripsi: String? = null,
    @SerializedName("nama_dosen") val namaDosen: String? = null,
    @SerializedName("total_mahasiswa") val totalMahasiswa: Int = 0,
    val peserta: List<UserDto>? = null
)

data class CourseRequest(
    @SerializedName("kode_mk") val kodeMk: String,
    @SerializedName("nama_mk") val namaMk: String,
    val sks: Int,
    val kelas: String,
    val semester: String,
    @SerializedName("tahun_ajaran") val tahunAjaran: String,
    val deskripsi: String? = null
)

data class EnrollStudentRequest(
    val identifier: String
)

data class CourseListResponse(
    val data: List<CourseDto>
)

data class CourseDetailResponse(
    val data: CourseDto
)