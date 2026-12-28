package com.example.aplikasihadirku.repositori

import com.example.aplikasihadirku.apiservice.HadirKuApiService
import com.example.aplikasihadirku.local.TokenManager
import com.example.aplikasihadirku.local.UserSession
import com.example.aplikasihadirku.model.AssignmentDto
import com.example.aplikasihadirku.model.AssignmentRequest
import com.example.aplikasihadirku.model.AuthResponse
import com.example.aplikasihadirku.model.BasicResponse
import com.example.aplikasihadirku.model.ClassSessionDto
import com.example.aplikasihadirku.model.CourseDto
import com.example.aplikasihadirku.model.CourseRecapResponse
import com.example.aplikasihadirku.model.CourseRequest
import com.example.aplikasihadirku.model.EnrollStudentRequest
import com.example.aplikasihadirku.model.LoginRequest
import com.example.aplikasihadirku.model.ManualAttendanceRequest
import com.example.aplikasihadirku.model.RefreshTokenRequest
import com.example.aplikasihadirku.model.RegisterRequest
import com.example.aplikasihadirku.model.SessionAttendanceResponse
import com.example.aplikasihadirku.model.SessionRequest
import com.example.aplikasihadirku.model.StudentRequest
import com.example.aplikasihadirku.model.SubmitAssignmentRequest
import com.example.aplikasihadirku.model.UpdateProfileRequest
import com.example.aplikasihadirku.model.UserDto
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import retrofit2.Response

class HadirKuRepository(
    private val apiService: HadirKuApiService,
    private val tokenManager: TokenManager
) {
    val sessionFlow: Flow<UserSession> = tokenManager.sessionFlow

    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message").takeIf { it.isNotBlank() }
                    ?: "Terjadi kesalahan (${response.code()})"
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    private suspend fun <T, R> safeApiCall(
        call: suspend () -> Response<T>,
        transform: suspend (T) -> R
    ): Result<R> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(transform(body))
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Tidak dapat terhubung ke server"))
        }
    }

    // ==================== AUTH & PROFILE ====================
    suspend fun register(request: RegisterRequest): Result<AuthResponse> {
        return safeApiCall({ apiService.register(request) }) { res ->
            val user = res.user
            if (!res.accessToken.isNullOrBlank() && !res.refreshToken.isNullOrBlank() && user != null) {
                tokenManager.saveSession(
                    accessToken = res.accessToken,
                    refreshToken = res.refreshToken,
                    userId = user.id,
                    namaLengkap = user.namaLengkap,
                    email = user.email,
                    nimNidn = user.nimNidn,
                    prodi = user.prodi,
                    role = user.role
                )
            }
            res
        }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return safeApiCall({ apiService.login(LoginRequest(email, password)) }) { res ->
            val user = res.user
            if (!res.accessToken.isNullOrBlank() && !res.refreshToken.isNullOrBlank() && user != null) {
                tokenManager.saveSession(
                    accessToken = res.accessToken,
                    refreshToken = res.refreshToken,
                    userId = user.id,
                    namaLengkap = user.namaLengkap,
                    email = user.email,
                    nimNidn = user.nimNidn,
                    prodi = user.prodi,
                    role = user.role
                )
            }
            res
        }
    }

    suspend fun logout(): Result<String> {
        val refreshToken = tokenManager.getRefreshToken()
        return try {
            if (!refreshToken.isNullOrBlank()) {
                apiService.logout(RefreshTokenRequest(refreshToken))
            }
            tokenManager.clearSession()
            Result.success("Berhasil keluar")
        } catch (e: Exception) {
            tokenManager.clearSession()
            Result.success("Sesi lokal dibersihkan")
        }
    }

    suspend fun getProfile(): Result<UserDto> {
        return safeApiCall({ apiService.getProfile() }) { res ->
            tokenManager.updateProfileCache(
                namaLengkap = res.data.namaLengkap,
                nimNidn = res.data.nimNidn,
                prodi = res.data.prodi,
                email = res.data.email,
                role = res.data.role,
                userId = res.data.id
            )
            res.data
        }
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<UserDto> {
        return safeApiCall({ apiService.updateProfile(request) }) { res ->
            tokenManager.updateProfileCache(
                namaLengkap = res.data.namaLengkap,
                nimNidn = res.data.nimNidn,
                prodi = res.data.prodi,
                email = res.data.email,
                role = res.data.role,
                userId = res.data.id
            )
            res.data
        }
    }

    // ==================== ADMIN / DATA MAHASISWA ====================
    suspend fun getStudents(search: String? = null): Result<List<UserDto>> =
        safeApiCall({ apiService.getStudents(search) }) { it.data }

    suspend fun createStudent(request: StudentRequest): Result<UserDto> =
        safeApiCall({ apiService.createStudent(request) }) { it.data }

    suspend fun updateStudent(id: Int, request: StudentRequest): Result<UserDto> =
        safeApiCall({ apiService.updateStudent(id, request) }) { it.data }

    suspend fun deleteStudent(id: Int): Result<BasicResponse> =
        safeApiCall({ apiService.deleteStudent(id) }) { it }

    // ==================== MATA KULIAH & ENROLLMENT ====================
    suspend fun getCourses(
        search: String? = null,
        semester: String? = null
    ): Result<List<CourseDto>> =
        safeApiCall({ apiService.getCourses(search = search, semester = semester) }) { it.data }

    suspend fun getCourseDetail(courseId: Int): Result<CourseDto> =
        safeApiCall({ apiService.getCourseDetail(courseId) }) { it.data }

    suspend fun createCourse(request: CourseRequest): Result<BasicResponse> =
        safeApiCall({ apiService.createCourse(request) }) { it }

    suspend fun updateCourse(courseId: Int, request: CourseRequest): Result<BasicResponse> =
        safeApiCall({ apiService.updateCourse(courseId, request) }) { it }

    suspend fun deleteCourse(courseId: Int): Result<BasicResponse> =
        safeApiCall({ apiService.deleteCourse(courseId) }) { it }

    suspend fun enrollStudent(courseId: Int, identifier: String): Result<BasicResponse> =
        safeApiCall({ apiService.enrollStudent(courseId, EnrollStudentRequest(identifier)) }) { it }

    suspend fun removeEnrollment(courseId: Int, mahasiswaId: Int): Result<BasicResponse> =
        safeApiCall({ apiService.removeEnrollment(courseId, mahasiswaId) }) { it }

    // ==================== SESI PERTEMUAN & PRESENSI ====================
    suspend fun getSessions(courseId: Int): Result<List<ClassSessionDto>> =
        safeApiCall({ apiService.getSessions(courseId) }) { it.data }

    suspend fun createSession(courseId: Int, request: SessionRequest): Result<BasicResponse> =
        safeApiCall({ apiService.createSession(courseId, request) }) { it }

    suspend fun updateSession(sessionId: Int, request: SessionRequest): Result<BasicResponse> =
        safeApiCall({ apiService.updateSession(sessionId, request) }) { it }

    suspend fun deleteSession(sessionId: Int): Result<BasicResponse> =
        safeApiCall({ apiService.deleteSession(sessionId) }) { it }

    suspend fun getSessionAttendances(sessionId: Int): Result<SessionAttendanceResponse> =
        safeApiCall({ apiService.getSessionAttendances(sessionId) }) { it }

    suspend fun checkInSelf(sessionId: Int): Result<BasicResponse> =
        safeApiCall({ apiService.checkInSelf(sessionId) }) { it }

    suspend fun updateManualAttendance(
        sessionId: Int,
        request: ManualAttendanceRequest
    ): Result<BasicResponse> =
        safeApiCall({ apiService.updateManualAttendance(sessionId, request) }) { it }

    suspend fun deleteAttendance(attendanceId: Int): Result<BasicResponse> =
        safeApiCall({ apiService.deleteAttendance(attendanceId) }) { it }

    suspend fun getCourseRecap(courseId: Int): Result<CourseRecapResponse> =
        safeApiCall({ apiService.getCourseRecap(courseId) }) { it }

    // ==================== TUGAS & PENGUMPULAN ====================
    suspend fun getAssignments(courseId: Int): Result<List<AssignmentDto>> =
        safeApiCall({ apiService.getAssignments(courseId) }) { it.data }

    suspend fun getAssignmentDetail(assignmentId: Int): Result<AssignmentDto> =
        safeApiCall({ apiService.getAssignmentDetail(assignmentId) }) { it.data }

    suspend fun createAssignment(courseId: Int, request: AssignmentRequest): Result<BasicResponse> =
        safeApiCall({ apiService.createAssignment(courseId, request) }) { it }

    suspend fun updateAssignment(assignmentId: Int, request: AssignmentRequest): Result<BasicResponse> =
        safeApiCall({ apiService.updateAssignment(assignmentId, request) }) { it }

    suspend fun deleteAssignment(assignmentId: Int): Result<BasicResponse> =
        safeApiCall({ apiService.deleteAssignment(assignmentId) }) { it }

    suspend fun submitAssignment(
        assignmentId: Int,
        request: SubmitAssignmentRequest
    ): Result<BasicResponse> =
        safeApiCall({ apiService.submitAssignment(assignmentId, request) }) { it }
}