package com.example.aplikasihadirku.apiservice

import com.example.aplikasihadirku.model.AssignmentDetailResponse
import com.example.aplikasihadirku.model.AssignmentListResponse
import com.example.aplikasihadirku.model.AssignmentRequest
import com.example.aplikasihadirku.model.AuthResponse
import com.example.aplikasihadirku.model.BasicResponse
import com.example.aplikasihadirku.model.CourseDetailResponse
import com.example.aplikasihadirku.model.CourseListResponse
import com.example.aplikasihadirku.model.CourseRecapResponse
import com.example.aplikasihadirku.model.CourseRequest
import com.example.aplikasihadirku.model.EnrollStudentRequest
import com.example.aplikasihadirku.model.LoginRequest
import com.example.aplikasihadirku.model.ManualAttendanceRequest
import com.example.aplikasihadirku.model.RefreshResponse
import com.example.aplikasihadirku.model.RefreshTokenRequest
import com.example.aplikasihadirku.model.RegisterRequest
import com.example.aplikasihadirku.model.SessionAttendanceResponse
import com.example.aplikasihadirku.model.SessionListResponse
import com.example.aplikasihadirku.model.SessionRequest
import com.example.aplikasihadirku.model.SingleUserResponse
import com.example.aplikasihadirku.model.StudentRequest
import com.example.aplikasihadirku.model.SubmitAssignmentRequest
import com.example.aplikasihadirku.model.UpdateProfileRequest
import com.example.aplikasihadirku.model.UserListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface HadirKuApiService {

    // ==================== AUTH & PROFILE (REQ-1, REQ-2, REQ-3) ====================
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshResponse>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<BasicResponse>

    @GET("api/users/me")
    suspend fun getProfile(): Response<SingleUserResponse>

    @PUT("api/users/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<SingleUserResponse>

    // ==================== ADMIN / DATA MAHASISWA (REQ-4) ====================
    @GET("api/users/students")
    suspend fun getStudents(@Query("search") search: String? = null): Response<UserListResponse>

    @POST("api/users/students")
    suspend fun createStudent(@Body request: StudentRequest): Response<SingleUserResponse>

    @PUT("api/users/students/{id}")
    suspend fun updateStudent(
        @Path("id") id: Int,
        @Body request: StudentRequest
    ): Response<SingleUserResponse>

    @DELETE("api/users/students/{id}")
    suspend fun deleteStudent(@Path("id") id: Int): Response<BasicResponse>

    // ==================== MATA KULIAH & ENROLLMENT (REQ-5, REQ-6) ====================
    @GET("api/courses")
    suspend fun getCourses(
        @Query("search") search: String? = null,
        @Query("semester") semester: String? = null
    ): Response<CourseListResponse>

    @GET("api/courses/{id}")
    suspend fun getCourseDetail(@Path("id") courseId: Int): Response<CourseDetailResponse>

    @POST("api/courses")
    suspend fun createCourse(@Body request: CourseRequest): Response<BasicResponse>

    @PUT("api/courses/{id}")
    suspend fun updateCourse(
        @Path("id") courseId: Int,
        @Body request: CourseRequest
    ): Response<BasicResponse>

    @DELETE("api/courses/{id}")
    suspend fun deleteCourse(@Path("id") courseId: Int): Response<BasicResponse>

    @POST("api/courses/{id}/enrollments")
    suspend fun enrollStudent(
        @Path("id") courseId: Int,
        @Body request: EnrollStudentRequest
    ): Response<BasicResponse>

    @DELETE("api/courses/{id}/enrollments/{mahasiswaId}")
    suspend fun removeEnrollment(
        @Path("id") courseId: Int,
        @Path("mahasiswaId") mahasiswaId: Int
    ): Response<BasicResponse>

    // ==================== SESI PERTEMUAN & PRESENSI (REQ-7, REQ-8, REQ-9) ====================
    @GET("api/sessions/course/{courseId}")
    suspend fun getSessions(@Path("courseId") courseId: Int): Response<SessionListResponse>

    @POST("api/sessions/course/{courseId}")
    suspend fun createSession(
        @Path("courseId") courseId: Int,
        @Body request: SessionRequest
    ): Response<BasicResponse>

    @PUT("api/sessions/{id}")
    suspend fun updateSession(
        @Path("id") sessionId: Int,
        @Body request: SessionRequest
    ): Response<BasicResponse>

    @DELETE("api/sessions/{id}")
    suspend fun deleteSession(@Path("id") sessionId: Int): Response<BasicResponse>

    @GET("api/attendances/session/{id}")
    suspend fun getSessionAttendances(
        @Path("id") sessionId: Int
    ): Response<SessionAttendanceResponse>

    @POST("api/attendances/session/{id}/checkin")
    suspend fun checkInSelf(@Path("id") sessionId: Int): Response<BasicResponse>

    @POST("api/attendances/session/{id}/manual")
    suspend fun updateManualAttendance(
        @Path("id") sessionId: Int,
        @Body request: ManualAttendanceRequest
    ): Response<BasicResponse>

    @DELETE("api/attendances/{id}")
    suspend fun deleteAttendance(
        @Path("id") attendanceId: Int
    ): Response<BasicResponse>

    @GET("api/recaps/course/{courseId}")
    suspend fun getCourseRecap(@Path("courseId") courseId: Int): Response<CourseRecapResponse>

    // ==================== TUGAS & PENGUMPULAN (REQ-10, REQ-11) ====================
    @GET("api/assignments/course/{courseId}")
    suspend fun getAssignments(@Path("courseId") courseId: Int): Response<AssignmentListResponse>

    @GET("api/assignments/{id}")
    suspend fun getAssignmentDetail(
        @Path("id") assignmentId: Int
    ): Response<AssignmentDetailResponse>

    @POST("api/assignments/course/{courseId}")
    suspend fun createAssignment(
        @Path("courseId") courseId: Int,
        @Body request: AssignmentRequest
    ): Response<BasicResponse>

    @PUT("api/assignments/{id}")
    suspend fun updateAssignment(
        @Path("id") assignmentId: Int,
        @Body request: AssignmentRequest
    ): Response<BasicResponse>

    @DELETE("api/assignments/{id}")
    suspend fun deleteAssignment(@Path("id") assignmentId: Int): Response<BasicResponse>

    @POST("api/assignments/{id}/submit")
    suspend fun submitAssignment(
        @Path("id") assignmentId: Int,
        @Body request: SubmitAssignmentRequest
    ): Response<BasicResponse>
}