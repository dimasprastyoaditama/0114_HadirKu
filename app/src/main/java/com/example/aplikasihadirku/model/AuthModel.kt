package com.example.aplikasihadirku.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerializedName("nim_nidn") val nimNidn: String,
    val prodi: String,
    val role: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UpdateProfileRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("nim_nidn") val nimNidn: String,
    val prodi: String,
    val password: String? = null
)

data class StudentRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerializedName("nim_nidn") val nimNidn: String,
    val prodi: String,
    val password: String? = null
)

data class UserDto(
    val id: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerializedName("nim_nidn") val nimNidn: String,
    val prodi: String? = null,
    val role: String
)

data class AuthResponse(
    val message: String? = null,
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    val user: UserDto? = null
)

data class RefreshResponse(
    @SerializedName("access_token") val accessToken: String
)

data class BasicResponse(
    val message: String,
    val id: Int? = null
)

data class UserListResponse(
    val data: List<UserDto>
)

data class SingleUserResponse(
    val data: UserDto
)