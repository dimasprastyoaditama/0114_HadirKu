package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class CourseDto(
    val id: Int,
    @SerializedName("dosen_id") val dosenId: Int = 0,
    @SerializedName("kode_mk") val kodeMk: String,
    @SerializedName("nama_mk") val namaMk: String,
    val sks: Int = 2,
    val semester: String,
    val ruang: String? = null,
    @SerializedName("jadwal_hari_jam") val jadwalHariJam: String? = null,
    @SerializedName("nama_dosen") val namaDosen: String? = null,
    @SerializedName("total_mahasiswa") val totalMahasiswa: Int = 0,
    val peserta: List<UserDto>? = null
)

data class CourseRequest(
    @SerializedName("kode_mk") val kodeMk: String,
    @SerializedName("nama_mk") val namaMk: String,
    val sks: Int,
    val semester: String,
    val ruang: String? = null,
    @SerializedName("jadwal_hari_jam") val jadwalHariJam: String? = null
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