package com.example.aplikasihadirku.uicontroller.route

interface DestinasiNavigasi {
    val route: String
    val titleRes: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = "Masuk HadirKu"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = "Beranda HadirKu"
}

object DestinasiProfile : DestinasiNavigasi {
    override val route = "profile"
    override val titleRes = "Profil Saya"
}

object DestinasiStudents : DestinasiNavigasi {
    override val route = "students"
    override val titleRes = "Kelola Mahasiswa"
}

object DestinasiCourses : DestinasiNavigasi {
    override val route = "courses"
    override val titleRes = "Mata Kuliah"
}

object DestinasiCourseForm : DestinasiNavigasi {
    override val route = "course_form"
    override val titleRes = "Tambah Mata Kuliah"
}

object DestinasiCourseCreate : DestinasiNavigasi {
    override val route = "course_create"
    override val titleRes = "Tambah Mata Kuliah"
}

object DestinasiCourseEdit : DestinasiNavigasi {
    override val route = "course_edit"
    override val titleRes = "Ubah Mata Kuliah"
    const val courseIdArg = "courseId"
    val routeWithArgs = "$route/{$courseIdArg}"
}

object DestinasiCourseDetail : DestinasiNavigasi {
    override val route = "course_detail"
    override val titleRes = "Detail Mata Kuliah"
    const val courseIdArg = "courseId"
    val routeWithArgs = "$route/{$courseIdArg}"
}

object DestinasiSessionDetail : DestinasiNavigasi {
    override val route = "session_detail"
    override val titleRes = "Detail Presensi Sesi"
    const val courseIdArg = "courseId"
    const val sessionIdArg = "sessionId"
    val routeWithArgs = "$route/{$courseIdArg}/{$sessionIdArg}"
}

object DestinasiAssignmentDetail : DestinasiNavigasi {
    override val route = "assignment_detail"
    override val titleRes = "Detail Tugas"
    const val courseIdArg = "courseId"
    const val assignmentIdArg = "assignmentId"
    val routeWithArgs = "$route/{$courseIdArg}/{$assignmentIdArg}"
}