package com.example.aplikasihadirku.uicontroller.route

interface DestinasiNavigasi {
    val route: String
    val titleRes: String
}

object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val titleRes = "HadirKu"
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = "Masuk"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = "Beranda"
}

object DestinasiProfile : DestinasiNavigasi {
    override val route = "profile"
    override val titleRes = "Profil Saya"
}

object DestinasiStudents : DestinasiNavigasi {
    override val route = "students"
    override val titleRes = "Data Mahasiswa"
}

object DestinasiCourseForm : DestinasiNavigasi {
    override val route = "course_form"
    override val titleRes = "Tambah Mata Kuliah"
}

object DestinasiCourseEdit : DestinasiNavigasi {
    override val route = "course_edit"
    const val courseIdArg = "courseId"
    val routeWithArgs = "$route/{$courseIdArg}"
    override val titleRes = "Ubah Mata Kuliah"
}

object DestinasiCourseDetail : DestinasiNavigasi {
    override val route = "course_detail"
    const val courseIdArg = "courseId"
    val routeWithArgs = "$route/{$courseIdArg}"
    override val titleRes = "Detail Mata Kuliah"
}

object DestinasiSessionDetail : DestinasiNavigasi {
    override val route = "session_detail"
    const val courseIdArg = "courseId"
    const val sessionIdArg = "sessionId"
    val routeWithArgs = "$route/{$courseIdArg}/{$sessionIdArg}"
    override val titleRes = "Detail Presensi Sesi"
}

object DestinasiAssignmentDetail : DestinasiNavigasi {
    override val route = "assignment_detail"
    const val courseIdArg = "courseId"
    const val assignmentIdArg = "assignmentId"
    val routeWithArgs = "$route/{$courseIdArg}/{$assignmentIdArg}"
    override val titleRes = "Detail Tugas"
}