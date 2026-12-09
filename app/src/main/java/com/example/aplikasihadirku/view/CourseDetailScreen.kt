package com.example.aplikasihadirku.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasihadirku.model.AssignmentDto
import com.example.aplikasihadirku.model.ClassSessionDto
import com.example.aplikasihadirku.model.LocalReportFile
import com.example.aplikasihadirku.model.StudentRecapDto
import com.example.aplikasihadirku.model.UserDto
import com.example.aplikasihadirku.viewmodel.AssignmentViewModel
import com.example.aplikasihadirku.viewmodel.CourseViewModel
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel
import com.example.aplikasihadirku.viewmodel.ReportViewModel
import com.example.aplikasihadirku.viewmodel.SessionViewModel

@Composable
fun CourseDetailScreen(
    courseId: Int,
    role: String,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToSessionDetail: (Int, Int) -> Unit,
    onNavigateToAssignmentDetail: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    courseViewModel: CourseViewModel = viewModel(factory = PenyediaViewModel.Factory),
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory),
    assignmentViewModel: AssignmentViewModel = viewModel(factory = PenyediaViewModel.Factory),
    reportViewModel: ReportViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val courseState by courseViewModel.uiState.collectAsState()
    val sessionState = sessionViewModel.uiState
    val assignmentState = assignmentViewModel.uiState
    val reportState = reportViewModel.uiState
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    var identifierInput by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCreateSessionDialog by remember { mutableStateOf(false) }
    var showCreateAssignmentDialog by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableIntStateOf(0) } // 0: Sesi, 1: Tugas, 2: Peserta, 3: Rekap
    var selectedExportFormat by remember { mutableStateOf("CSV") }

    LaunchedEffect(courseId) {
        courseViewModel.clearMessages()
        sessionViewModel.clearMessages()
        assignmentViewModel.clearMessages()
        reportViewModel.clearMessage()
        courseViewModel.loadCourseDetail(courseId)
        sessionViewModel.loadSessions(courseId)
        assignmentViewModel.loadAssignments(courseId)
        sessionViewModel.loadCourseRecap(courseId)
        reportViewModel.loadSavedReports()
    }

    DisposableEffect(lifecycleOwner, courseId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                courseViewModel.loadCourseDetail(courseId)
                sessionViewModel.loadSessions(courseId)
                assignmentViewModel.loadAssignments(courseId)
                sessionViewModel.loadCourseRecap(courseId)
                reportViewModel.loadSavedReports()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(courseState.actionCompleted) {
        if (courseState.actionCompleted && courseState.selectedCourse == null) {
            courseViewModel.clearMessages()
            onNavigateBack()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Mata Kuliah") },
            text = {
                Text("Yakin ingin menghapus mata kuliah ini? Data sesi, kehadiran, dan tugas terkait juga dapat terdampak.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        courseViewModel.deleteCourse(courseId)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showCreateSessionDialog) {
        val nextPertemuan = (sessionState.sessions.maxOfOrNull { it.pertemuanKe } ?: 0) + 1
        SessionFormDialog(
            title = "Buka Sesi Pertemuan Baru",
            initialSession = null,
            defaultPertemuanKe = nextPertemuan,
            onDismiss = { showCreateSessionDialog = false },
            onConfirm = { pertemuanKe, topik, tanggal, jamBuka, jamTutup, modePresensi, status ->
                showCreateSessionDialog = false
                sessionViewModel.createSession(
                    courseId = courseId,
                    pertemuanKe = pertemuanKe,
                    topik = topik,
                    hariTanggal = tanggal,
                    jamBuka = jamBuka,
                    jamTutup = jamTutup,
                    modePresensi = modePresensi,
                    status = status
                )
            }
        )
    }

    if (showCreateAssignmentDialog) {
        AssignmentFormDialog(
            title = "Buat Tugas Baru",
            initialAssignment = null,
            onDismiss = { showCreateAssignmentDialog = false },
            onConfirm = { judul, instruksi, waktuBuka, deadlineAt ->
                showCreateAssignmentDialog = false
                assignmentViewModel.createAssignment(
                    courseId = courseId,
                    judul = judul,
                    instruksi = instruksi,
                    waktuBuka = waktuBuka,
                    deadlineAt = deadlineAt
                )
            }
        )
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Detail Mata Kuliah",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (role == "DOSEN") {
                        IconButton(onClick = { onNavigateToEdit(courseId) }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah Mata Kuliah")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Mata Kuliah",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (courseState.isLoadingDetail && courseState.selectedCourse == null) {
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        } else {
            val course = courseState.selectedCourse
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                courseState.errorMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = true) }
                }
                courseState.successMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = false) }
                }
                sessionState.errorMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = true) }
                }
                sessionState.successMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = false) }
                }
                assignmentState.errorMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = true) }
                }
                assignmentState.successMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = false) }
                }
                reportState.message?.let { msg ->
                    item { StatusBanner(message = msg, isError = reportState.isError) }
                }

                if (course != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${course.kodeMk} • ${course.sks} SKS • ${course.semester}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = course.namaMk,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "Dosen Pengampu: ${course.namaDosen ?: "-"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Ruang: ${course.ruang?.ifBlank { "-" } ?: "-"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Jadwal: ${course.jadwalHariJam?.ifBlank { "-" } ?: "-"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Total Peserta: ${course.peserta?.size ?: course.totalMahasiswa}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    item {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedSection == 0,
                                    onClick = { selectedSection = 0 },
                                    label = { Text("Sesi (${sessionState.sessions.size})") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedSection == 1,
                                    onClick = { selectedSection = 1 },
                                    label = { Text("Tugas (${assignmentState.assignments.size})") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedSection == 2,
                                    onClick = { selectedSection = 2 },
                                    label = { Text("Peserta (${course.peserta?.size ?: 0})") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedSection == 3,
                                    onClick = {
                                        selectedSection = 3
                                        sessionViewModel.loadCourseRecap(courseId)
                                        reportViewModel.loadSavedReports()
                                    },
                                    label = { Text("Rekap") }
                                )
                            }
                        }
                    }

                    when (selectedSection) {
                        0 -> {
                            if (role == "DOSEN") {
                                item {
                                    Button(
                                        onClick = { showCreateSessionDialog = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                        Text("  Buka Sesi Pertemuan")
                                    }
                                }
                            }

                            if (sessionState.sessions.isEmpty()) {
                                item {
                                    Text(
                                        text = "Belum ada sesi pertemuan untuk mata kuliah ini.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(sessionState.sessions, key = { it.id }) { session ->
                                    SessionItemCard(
                                        session = session,
                                        role = role,
                                        onOpenDetail = { onNavigateToSessionDetail(courseId, session.id) },
                                        onSelfCheckIn = { sessionViewModel.checkInSelf(courseId, session.id) }
                                    )
                                }
                            }
                        }

                        1 -> {
                            if (role == "DOSEN") {
                                item {
                                    Button(
                                        onClick = { showCreateAssignmentDialog = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                        Text("  Tambah Tugas Baru")
                                    }
                                }
                            }

                            if (assignmentState.assignments.isEmpty()) {
                                item {
                                    Text(
                                        text = "Belum ada tugas pada mata kuliah ini.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(assignmentState.assignments, key = { it.id }) { assignment ->
                                    AssignmentItemCard(
                                        assignment = assignment,
                                        role = role,
                                        onOpenDetail = { onNavigateToAssignmentDetail(courseId, assignment.id) }
                                    )
                                }
                            }
                        }

                        2 -> {
                            if (role == "DOSEN") {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Daftarkan Mahasiswa ke Kelas",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            OutlinedTextField(
                                                value = identifierInput,
                                                onValueChange = { identifierInput = it },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                label = { Text("NIM atau Email Mahasiswa (*.ac.id)") }
                                            )
                                            Button(
                                                onClick = {
                                                    val target = identifierInput.trim()
                                                    courseViewModel.enrollStudent(courseId, target)
                                                    identifierInput = ""
                                                },
                                                enabled = !courseState.isSubmitting,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                if (courseState.isSubmitting) {
                                                    CircularProgressIndicator(
                                                        strokeWidth = 2.dp,
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                } else {
                                                    Text("Tambah Peserta")
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val pesertaList = course.peserta.orEmpty()
                            if (pesertaList.isEmpty()) {
                                item {
                                    Text(
                                        text = "Belum ada mahasiswa terdaftar pada mata kuliah ini.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(pesertaList, key = { it.id }) { student ->
                                    ParticipantCard(
                                        student = student,
                                        canRemove = role == "DOSEN",
                                        onRemove = { courseViewModel.removeEnrollment(courseId, student.id) }
                                    )
                                }
                            }
                        }

                        3 -> {
                            val recap = sessionState.courseRecap
                            val totalPertemuan = recap?.totalPertemuan ?: sessionState.sessions.size
                            val recapItems = recap?.data.orEmpty()

                            item {
                                Text(
                                    text = "Rekap Kehadiran (Total $totalPertemuan Pertemuan)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (selectedExportFormat == "CSV") {
                                        Button(
                                            onClick = {
                                                selectedExportFormat = "CSV"
                                                reportViewModel.exportRecap(
                                                    course = course,
                                                    totalPertemuan = totalPertemuan,
                                                    recapList = recapItems,
                                                    format = "CSV"
                                                )
                                            },
                                            enabled = !reportState.isExporting,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Ekspor CSV")
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = {
                                                selectedExportFormat = "CSV"
                                                reportViewModel.exportRecap(
                                                    course = course,
                                                    totalPertemuan = totalPertemuan,
                                                    recapList = recapItems,
                                                    format = "CSV"
                                                )
                                            },
                                            enabled = !reportState.isExporting,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Ekspor CSV")
                                        }
                                    }

                                    if (selectedExportFormat == "TXT") {
                                        Button(
                                            onClick = {
                                                selectedExportFormat = "TXT"
                                                reportViewModel.exportRecap(
                                                    course = course,
                                                    totalPertemuan = totalPertemuan,
                                                    recapList = recapItems,
                                                    format = "TXT"
                                                )
                                            },
                                            enabled = !reportState.isExporting,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Ekspor TXT")
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = {
                                                selectedExportFormat = "TXT"
                                                reportViewModel.exportRecap(
                                                    course = course,
                                                    totalPertemuan = totalPertemuan,
                                                    recapList = recapItems,
                                                    format = "TXT"
                                                )
                                            },
                                            enabled = !reportState.isExporting,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Ekspor TXT")
                                        }
                                    }
                                }
                            }

                            if (recapItems.isEmpty()) {
                                item {
                                    Text(
                                        text = "Data rekap kehadiran belum tersedia.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(recapItems, key = { it.mahasiswaId }) { item ->
                                    RecapItemCard(item = item)
                                }
                            }

                            if (reportState.reports.isNotEmpty()) {
                                item {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    Text(
                                        text = "Riwayat Berkas Laporan Lokal (${reportState.reports.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                items(reportState.reports, key = { it.fileUri }) { report ->
                                    LocalReportCard(
                                        report = report,
                                        onOpen = {
                                            runCatching {
                                                context.startActivity(reportViewModel.getOpenIntent(report))
                                            }.onFailure {
                                                Toast.makeText(
                                                    context,
                                                    "Tidak ada aplikasi pembuka berkas ${report.format}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        onDelete = { reportViewModel.deleteReport(report) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalReportCard(
    report: LocalReportFile,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${report.format} • ${report.sizeBytes} bytes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Laporan",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun AssignmentItemCard(
    assignment: AssignmentDto,
    role: String,
    onOpenDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tugas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = assignment.status,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = assignment.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tenggat: ${assignment.deadlineAt.replace("T", " ").take(19)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (role == "DOSEN") {
                Text(
                    text = "Terkumpul: ${assignment.totalDikumpulkan} Mahasiswa",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            } else {
                val statusSub = if (assignment.mySubmission != null) "SUDAH DIKUMPULKAN" else "BELUM DIKUMPULKAN"
                Text(
                    text = "Status Anda: $statusSub",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(
                onClick = onOpenDetail,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (role == "DOSEN") "Lihat Pengumpulan" else "Detail & Kumpulkan")
            }
        }
    }
}

@Composable
fun AssignmentFormDialog(
    title: String,
    initialAssignment: AssignmentDto?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var judul by remember { mutableStateOf(initialAssignment?.judul.orEmpty()) }
    var instruksi by remember { mutableStateOf(initialAssignment?.instruksi.orEmpty()) }
    var waktuBuka by remember {
        mutableStateOf(
            initialAssignment?.waktuBuka?.replace("T", " ")?.take(19) ?: "2026-12-09 08:00:00"
        )
    }
    var deadlineAt by remember {
        mutableStateOf(
            initialAssignment?.deadlineAt?.replace("T", " ")?.take(19) ?: "2026-12-16 23:59:00"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    singleLine = true,
                    label = { Text("Judul Tugas") }
                )
                OutlinedTextField(
                    value = instruksi,
                    onValueChange = { instruksi = it },
                    label = { Text("Instruksi Tugas (opsional)") }
                )
                OutlinedTextField(
                    value = waktuBuka,
                    onValueChange = { waktuBuka = it },
                    singleLine = true,
                    label = { Text("Waktu Buka (YYYY-MM-DD HH:MM:SS)") }
                )
                OutlinedTextField(
                    value = deadlineAt,
                    onValueChange = { deadlineAt = it },
                    singleLine = true,
                    label = { Text("Deadline (YYYY-MM-DD HH:MM:SS)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(judul, instruksi, waktuBuka, deadlineAt) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun SessionItemCard(
    session: ClassSessionDto,
    role: String,
    onOpenDetail: () -> Unit,
    onSelfCheckIn: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pertemuan ${session.pertemuanKe}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${session.status} • ${session.modePresensi}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = session.topik,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${session.hariTanggal.take(10)} | ${session.jamBuka} - ${session.jamTutup}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (role == "DOSEN") {
                Text(
                    text = "Total Hadir: ${session.totalHadir} Mahasiswa",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            } else {
                val statusSaya = session.myAttendanceStatus ?: "BELUM PRESENSI"
                Text(
                    text = "Status Anda: $statusSaya",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (session.status == "OPEN" && session.modePresensi == "MANDIRI" && session.myAttendanceStatus != "HADIR") {
                    Button(
                        onClick = onSelfCheckIn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check-In Mandiri (HADIR)")
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenDetail,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (role == "DOSEN") "Kelola Presensi Sesi" else "Lihat Detail Sesi")
            }
        }
    }
}

@Composable
private fun RecapItemCard(item: StudentRecapDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.namaLengkap,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${item.persentaseKehadiran}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "NIM: ${item.nimNidn ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Hadir: ${item.hadir} • Izin: ${item.izin} • Sakit: ${item.sakit} • Alpa: ${item.alpa}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SessionFormDialog(
    title: String,
    initialSession: ClassSessionDto?,
    defaultPertemuanKe: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String, String, String, String) -> Unit
) {
    var pertemuanText by remember {
        mutableStateOf((initialSession?.pertemuanKe ?: defaultPertemuanKe).toString())
    }
    var topik by remember { mutableStateOf(initialSession?.topik.orEmpty()) }
    var tanggal by remember {
        mutableStateOf(initialSession?.hariTanggal?.take(10) ?: "2026-12-09")
    }
    var jamBuka by remember { mutableStateOf(initialSession?.jamBuka ?: "08:00:00") }
    var jamTutup by remember { mutableStateOf(initialSession?.jamTutup ?: "10:00:00") }
    var modePresensi by remember { mutableStateOf(initialSession?.modePresensi ?: "MANDIRI") }
    var status by remember { mutableStateOf(initialSession?.status ?: "OPEN") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pertemuanText,
                    onValueChange = { pertemuanText = it.filter { ch -> ch.isDigit() } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Pertemuan Ke-") }
                )
                OutlinedTextField(
                    value = topik,
                    onValueChange = { topik = it },
                    singleLine = true,
                    label = { Text("Topik Pertemuan") }
                )
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    singleLine = true,
                    label = { Text("Tanggal (YYYY-MM-DD)") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jamBuka,
                        onValueChange = { jamBuka = it },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        label = { Text("Jam Buka") }
                    )
                    OutlinedTextField(
                        value = jamTutup,
                        onValueChange = { jamTutup = it },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        label = { Text("Jam Tutup") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = modePresensi == "MANDIRI",
                        onClick = { modePresensi = "MANDIRI" },
                        label = { Text("MANDIRI") }
                    )
                    FilterChip(
                        selected = modePresensi == "ABSEN_PANGGIL",
                        onClick = { modePresensi = "ABSEN_PANGGIL" },
                        label = { Text("ABSEN_PANGGIL") }
                    )
                }
                if (initialSession != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = status == "OPEN",
                            onClick = { status = "OPEN" },
                            label = { Text("OPEN") }
                        )
                        FilterChip(
                            selected = status == "CLOSED",
                            onClick = { status = "CLOSED" },
                            label = { Text("CLOSED") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ke = pertemuanText.toIntOrNull() ?: defaultPertemuanKe
                    onConfirm(ke, topik, tanggal, jamBuka, jamTutup, modePresensi, status)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun ParticipantCard(
    student: UserDto,
    canRemove: Boolean,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = student.namaLengkap,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${student.nimNidn ?: "-"} • ${student.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                student.prodi?.takeIf { it.isNotBlank() }?.let { prodi ->
                    Text(
                        text = prodi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (canRemove) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus dari Kelas",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}