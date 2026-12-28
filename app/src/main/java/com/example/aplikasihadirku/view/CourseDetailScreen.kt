package com.example.aplikasihadirku.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.GroupOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
    var identifierTouched by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCreateSessionDialog by remember { mutableStateOf(false) }
    var showCreateAssignmentDialog by remember { mutableStateOf(false) }
    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0: Sesi, 1: Tugas, 2: Peserta, 3: Rekap
    var selectedExportFormat by rememberSaveable { mutableStateOf("CSV") }
    var sessionSearchQuery by rememberSaveable { mutableStateOf("") }
    var assignmentSearchQuery by rememberSaveable { mutableStateOf("") }
    var renamingReport by remember { mutableStateOf<LocalReportFile?>(null) }
    var deletingReport by remember { mutableStateOf<LocalReportFile?>(null) }

    val rawEnrollError = FormValidation.validateEnrollIdentifier(identifierInput)
    val enrollError = if (identifierTouched || identifierInput.isNotEmpty()) rawEnrollError else null

    LaunchedEffect(courseId, role) {
        courseViewModel.clearMessages()
        sessionViewModel.clearMessages()
        assignmentViewModel.clearMessages()
        reportViewModel.clearMessage()
        courseViewModel.loadCourseDetail(courseId)
        sessionViewModel.loadSessions(courseId)
        assignmentViewModel.loadAssignments(courseId)
        if (role == "DOSEN") {
            sessionViewModel.loadCourseRecap(courseId)
            reportViewModel.loadSavedReports()
        } else if (selectedSection == 3) {
            selectedSection = 0
        }
    }

    DisposableEffect(lifecycleOwner, courseId, role) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                courseViewModel.loadCourseDetail(courseId)
                sessionViewModel.loadSessions(courseId)
                assignmentViewModel.loadAssignments(courseId)
                if (role == "DOSEN") {
                    sessionViewModel.loadCourseRecap(courseId)
                    reportViewModel.loadSavedReports()
                }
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

    LaunchedEffect(courseState.successMessage) {
        if (courseState.successMessage != null && identifierInput.isNotBlank()) {
            identifierInput = ""
            identifierTouched = false
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!courseState.isSubmitting) showDeleteDialog = false },
            title = { Text("Hapus Mata Kuliah") },
            text = {
                Text("Yakin ingin menghapus mata kuliah ini? Data sesi, kehadiran, dan tugas terkait juga dapat terdampak.")
            },
            confirmButton = {
                TextButton(
                    enabled = !courseState.isSubmitting,
                    onClick = {
                        showDeleteDialog = false
                        courseViewModel.deleteCourse(courseId)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !courseState.isSubmitting,
                    onClick = { showDeleteDialog = false }
                ) {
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
            isSubmitting = sessionState.isLoading,
            errorMessage = sessionState.errorMessage,
            onDismiss = {
                sessionViewModel.clearMessages()
                showCreateSessionDialog = false
            },
            onConfirm = { pertemuanKe, topik, tanggal, jamBuka, jamTutup, modePresensi, status ->
                sessionViewModel.createSession(
                    courseId = courseId,
                    pertemuanKe = pertemuanKe,
                    topik = topik,
                    hariTanggal = tanggal,
                    jamBuka = jamBuka,
                    jamTutup = jamTutup,
                    modePresensi = modePresensi,
                    status = status,
                    onSuccess = { showCreateSessionDialog = false }
                )
            }
        )
    }

    if (showCreateAssignmentDialog) {
        AssignmentFormDialog(
            title = "Buat Tugas Baru",
            initialAssignment = null,
            isSubmitting = assignmentState.isLoading,
            errorMessage = assignmentState.errorMessage,
            onDismiss = {
                assignmentViewModel.clearMessages()
                showCreateAssignmentDialog = false
            },
            onConfirm = { judul, instruksi, waktuBuka, deadlineAt ->
                assignmentViewModel.createAssignment(
                    courseId = courseId,
                    judul = judul,
                    instruksi = instruksi,
                    waktuBuka = waktuBuka,
                    deadlineAt = deadlineAt,
                    onSuccess = { showCreateAssignmentDialog = false }
                )
            }
        )
    }

    reportState.previewReport?.let { report ->
        ReportPreviewDialog(
            report = report,
            content = reportState.previewContent,
            isLoading = reportState.isLoadingPreview,
            onDismiss = { reportViewModel.dismissPreview() },
            onOpenExternal = {
                runCatching {
                    context.startActivity(reportViewModel.getOpenIntent(report))
                }.onFailure {
                    Toast.makeText(
                        context,
                        "Tidak ada aplikasi pembuka berkas ${report.format}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    renamingReport?.let { report ->
        RenameReportDialog(
            report = report,
            onDismiss = { renamingReport = null },
            onConfirm = { newName ->
                reportViewModel.renameReport(report, newName) {
                    renamingReport = null
                }
            }
        )
    }

    deletingReport?.let { report ->
        AlertDialog(
            onDismissRequest = { deletingReport = null },
            title = { Text("Hapus Berkas Laporan") },
            text = { Text("Yakin ingin menghapus berkas \"${report.fileName}\" dari penyimpanan lokal?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        reportViewModel.deleteReport(report)
                        deletingReport = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReport = null }) {
                    Text("Batal")
                }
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
                if (!showCreateSessionDialog) {
                    sessionState.errorMessage?.let { msg ->
                        item { StatusBanner(message = msg, isError = true) }
                    }
                }
                sessionState.successMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = false) }
                }
                if (!showCreateAssignmentDialog) {
                    assignmentState.errorMessage?.let { msg ->
                        item { StatusBanner(message = msg, isError = true) }
                    }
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
                                    text = "Total Peserta: ${course.peserta?.size ?: course.totalMahasiswa} Mahasiswa",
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
                            if (role == "DOSEN") {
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
                    }

                    when (selectedSection) {
                        0 -> {
                            val filteredSessions = if (sessionSearchQuery.isNotBlank()) {
                                val q = sessionSearchQuery.trim().lowercase()
                                sessionState.sessions.filter {
                                    it.topik.lowercase().contains(q) ||
                                        it.hariTanggal.lowercase().contains(q) ||
                                        it.modePresensi.lowercase().contains(q) ||
                                        it.status.lowercase().contains(q) ||
                                        "pertemuan ${it.pertemuanKe}".contains(q)
                                }
                            } else {
                                sessionState.sessions
                            }

                            if (role == "DOSEN") {
                                item {
                                    Button(
                                        onClick = {
                                            sessionViewModel.clearMessages()
                                            showCreateSessionDialog = true
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Buka Sesi Pertemuan")
                                    }
                                }
                            }

                            if (sessionState.sessions.isNotEmpty()) {
                                item {
                                    OutlinedTextField(
                                        value = sessionSearchQuery,
                                        onValueChange = { sessionSearchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        label = { Text("Cari topik, tanggal, mode, atau status sesi") },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                                        },
                                        trailingIcon = {
                                            if (sessionSearchQuery.isNotEmpty()) {
                                                IconButton(onClick = { sessionSearchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Clear,
                                                        contentDescription = "Hapus pencarian"
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            if (sessionState.sessions.isEmpty()) {
                                item {
                                    HadirKuEmptyState(
                                        icon = Icons.Default.EventBusy,
                                        title = "Belum Ada Sesi Pertemuan",
                                        description = if (role == "DOSEN") {
                                            "Belum ada sesi perkuliahan yang dibuka untuk mata kuliah ini."
                                        } else {
                                            "Dosen belum membuka sesi pertemuan pada mata kuliah ini."
                                        },
                                        actionLabel = if (role == "DOSEN") "Buka Sesi Pertemuan" else null,
                                        onActionClick = if (role == "DOSEN") {
                                            {
                                                sessionViewModel.clearMessages()
                                                showCreateSessionDialog = true
                                            }
                                        } else null
                                    )
                                }
                            } else if (filteredSessions.isEmpty()) {
                                item {
                                    HadirKuEmptyState(
                                        icon = Icons.Default.SearchOff,
                                        title = "Sesi Tidak Ditemukan",
                                        description = "Tidak ada sesi pertemuan yang cocok dengan kata kunci \"${sessionSearchQuery.trim()}\"."
                                    )
                                }
                            } else {
                                items(filteredSessions, key = { it.id }) { session ->
                                    SessionItemCard(
                                        session = session,
                                        role = role,
                                        isSubmitting = sessionState.isLoading,
                                        onOpenDetail = { onNavigateToSessionDetail(courseId, session.id) },
                                        onSelfCheckIn = { sessionViewModel.checkInSelf(courseId, session.id) }
                                    )
                                }
                            }
                        }

                        1 -> {
                            val filteredAssignments = if (assignmentSearchQuery.isNotBlank()) {
                                val q = assignmentSearchQuery.trim().lowercase()
                                assignmentState.assignments.filter {
                                    it.judul.lowercase().contains(q) ||
                                        it.instruksi.orEmpty().lowercase().contains(q) ||
                                        it.status.lowercase().contains(q)
                                }
                            } else {
                                assignmentState.assignments
                            }

                            if (role == "DOSEN") {
                                item {
                                    Button(
                                        onClick = {
                                            assignmentViewModel.clearMessages()
                                            showCreateAssignmentDialog = true
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Tambah Tugas Baru")
                                    }
                                }
                            }

                            if (assignmentState.assignments.isNotEmpty()) {
                                item {
                                    OutlinedTextField(
                                        value = assignmentSearchQuery,
                                        onValueChange = { assignmentSearchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        label = { Text("Cari judul, instruksi, atau status tugas") },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                                        },
                                        trailingIcon = {
                                            if (assignmentSearchQuery.isNotEmpty()) {
                                                IconButton(onClick = { assignmentSearchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Clear,
                                                        contentDescription = "Hapus pencarian"
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            if (assignmentState.assignments.isEmpty()) {
                                item {
                                    HadirKuEmptyState(
                                        icon = Icons.AutoMirrored.Filled.Assignment,
                                        title = "Belum Ada Tugas",
                                        description = if (role == "DOSEN") {
                                            "Belum ada tugas yang diberikan pada mata kuliah ini."
                                        } else {
                                            "Belum ada tugas perkuliahan yang tersedia saat ini."
                                        },
                                        actionLabel = if (role == "DOSEN") "Tambah Tugas Baru" else null,
                                        onActionClick = if (role == "DOSEN") {
                                            {
                                                assignmentViewModel.clearMessages()
                                                showCreateAssignmentDialog = true
                                            }
                                        } else null
                                    )
                                }
                            } else if (filteredAssignments.isEmpty()) {
                                item {
                                    HadirKuEmptyState(
                                        icon = Icons.Default.SearchOff,
                                        title = "Tugas Tidak Ditemukan",
                                        description = "Tidak ada tugas yang cocok dengan kata kunci \"${assignmentSearchQuery.trim()}\"."
                                    )
                                }
                            } else {
                                items(filteredAssignments, key = { it.id }) { assignment ->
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
                                                onValueChange = {
                                                    identifierInput = it
                                                    identifierTouched = true
                                                    if (courseState.errorMessage != null || courseState.successMessage != null) {
                                                        courseViewModel.clearMessages()
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                isError = enrollError != null,
                                                supportingText = {
                                                    FieldSupportingText(
                                                        errorText = enrollError,
                                                        helperText = "Masukkan NIM atau email akademik (*.ac.id)"
                                                    )
                                                },
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                label = { Text("NIM atau Email Mahasiswa (*.ac.id) *") }
                                            )
                                            Button(
                                                onClick = {
                                                    identifierTouched = true
                                                    if (rawEnrollError == null) {
                                                        courseViewModel.enrollStudent(courseId, identifierInput.trim())
                                                    }
                                                },
                                                enabled = rawEnrollError == null && !courseState.isSubmitting,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                if (courseState.isSubmitting) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(20.dp),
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
                                    HadirKuEmptyState(
                                        icon = Icons.Default.GroupOff,
                                        title = "Belum Ada Peserta Kelas",
                                        description = if (role == "DOSEN") {
                                            "Belum ada mahasiswa yang terdaftar. Gunakan formulir di atas untuk mendaftarkan mahasiswa."
                                        } else {
                                            "Belum ada data peserta yang terdaftar pada mata kuliah ini."
                                        }
                                    )
                                }
                            } else {
                                items(pesertaList, key = { it.id }) { student ->
                                    ParticipantCard(
                                        student = student,
                                        canRemove = role == "DOSEN" && !courseState.isSubmitting,
                                        onRemove = { courseViewModel.removeEnrollment(courseId, student.id) }
                                    )
                                }
                            }
                        }

                        3 -> if (role == "DOSEN") {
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
                                    HadirKuEmptyState(
                                        icon = Icons.Default.Assessment,
                                        title = "Data Rekap Belum Tersedia",
                                        description = "Rekap kehadiran akan muncul setelah ada peserta dan sesi pertemuan pada mata kuliah ini."
                                    )
                                }
                            } else {
                                items(recapItems, key = { it.mahasiswaId }) { item ->
                                    RecapItemCard(item = item)
                                }
                            }

                            if (reportState.reports.isNotEmpty()) {
                                val filteredReports = if (reportState.searchQuery.isNotBlank()) {
                                    val q = reportState.searchQuery.trim().lowercase()
                                    reportState.reports.filter {
                                        it.fileName.lowercase().contains(q) ||
                                            it.format.lowercase().contains(q)
                                    }
                                } else {
                                    reportState.reports
                                }

                                item {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    Text(
                                        text = "Riwayat Berkas Laporan Lokal (${filteredReports.size}/${reportState.reports.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                item {
                                    OutlinedTextField(
                                        value = reportState.searchQuery,
                                        onValueChange = { reportViewModel.updateSearchQuery(it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        label = { Text("Cari nama berkas laporan (.csv / .txt)") },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                                        },
                                        trailingIcon = {
                                            if (reportState.searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { reportViewModel.updateSearchQuery("") }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Clear,
                                                        contentDescription = "Hapus pencarian"
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }

                                if (filteredReports.isEmpty()) {
                                    item {
                                        HadirKuEmptyState(
                                            icon = Icons.Default.SearchOff,
                                            title = "Berkas Tidak Ditemukan",
                                            description = "Tidak ada berkas laporan lokal yang cocok dengan \"${reportState.searchQuery.trim()}\"."
                                        )
                                    }
                                } else {
                                    items(filteredReports, key = { it.fileUri }) { report ->
                                        LocalReportCard(
                                            report = report,
                                            onPreview = { reportViewModel.openPreview(report) },
                                            onRename = { renamingReport = report },
                                            onOpenExternal = {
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
                                            onDelete = { deletingReport = report }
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
}

@Composable
private fun LocalReportCard(
    report: LocalReportFile,
    onPreview: () -> Unit,
    onRename: () -> Unit,
    onOpenExternal: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = report.fileName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${report.format} • ${formatFileSize(report.sizeBytes)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPreview) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Pratinjau Isi Laporan"
                    )
                }
                IconButton(onClick = onRename) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Ubah Nama Berkas"
                    )
                }
                IconButton(onClick = onOpenExternal) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Buka di Aplikasi Lain"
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
}

@Composable
private fun ReportPreviewDialog(
    report: LocalReportFile,
    content: String?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pratinjau: ${report.fileName}") },
        text = {
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                ) {
                    Text(
                        text = content?.ifBlank { "(Berkas kosong)" } ?: "(Tidak ada isi berkas)",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        },
        dismissButton = {
            TextButton(onClick = onOpenExternal) {
                Text("Buka di App Lain")
            }
        }
    )
}

@Composable
private fun RenameReportDialog(
    report: LocalReportFile,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val ext = if (report.format.equals("TXT", ignoreCase = true)) "txt" else "csv"
    val initialBase = report.fileName.removeSuffix(".$ext").removeSuffix(".${ext.uppercase()}")
    var newName by remember(report) { mutableStateOf(initialBase) }
    var touched by remember(report) { mutableStateOf(false) }
    val errorText = if (touched && newName.trim().isEmpty()) {
        "Nama berkas tidak boleh kosong."
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Nama Berkas") },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = {
                    newName = it
                    touched = true
                },
                singleLine = true,
                isError = errorText != null,
                supportingText = {
                    FieldSupportingText(
                        errorText = errorText,
                        helperText = "Ekstensi .$ext akan ditambahkan otomatis"
                    )
                },
                label = { Text("Nama Berkas Baru *") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = newName.trim().isNotEmpty(),
                onClick = {
                    touched = true
                    if (newName.trim().isNotEmpty()) {
                        onConfirm(newName.trim())
                    }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tugas Kuliah",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                SessionOrTaskStatusBadge(status = assignment.status)
            }
            Text(
                text = assignment.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tenggat Waktu: ${assignment.deadlineAt.replace("T", " ").take(19)}",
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Status Anda:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SubmissionStatusBadge(
                        isSubmitted = assignment.mySubmission != null,
                        isPastDeadline = assignment.isPastDeadline
                    )
                }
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
    onConfirm: (String, String, String, String) -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    val defaultOpen = remember {
        SimpleDateFormat("yyyy-MM-dd 08:00:00", Locale.US).format(Date())
    }
    val defaultDeadline = remember {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 7) }
        SimpleDateFormat("yyyy-MM-dd 23:59:00", Locale.US).format(cal.time)
    }

    var judul by remember(initialAssignment) { mutableStateOf(initialAssignment?.judul.orEmpty()) }
    var instruksi by remember(initialAssignment) { mutableStateOf(initialAssignment?.instruksi.orEmpty()) }
    var waktuBuka by remember(initialAssignment) {
        mutableStateOf(
            initialAssignment?.waktuBuka?.replace("T", " ")?.take(19) ?: defaultOpen
        )
    }
    var deadlineAt by remember(initialAssignment) {
        mutableStateOf(
            initialAssignment?.deadlineAt?.replace("T", " ")?.take(19) ?: defaultDeadline
        )
    }

    var judulTouched by remember(initialAssignment) { mutableStateOf(false) }
    var waktuBukaTouched by remember(initialAssignment) { mutableStateOf(false) }
    var deadlineTouched by remember(initialAssignment) { mutableStateOf(false) }

    val rawJudulError = FormValidation.validateRequired(judul, "Judul tugas")
    val rawWaktuBukaError = FormValidation.validateDateTimeYyyyMmDdHhMmSs(waktuBuka, "Waktu buka")
    val rawDeadlineFormatError = FormValidation.validateDateTimeYyyyMmDdHhMmSs(deadlineAt, "Tenggat waktu")
    val rawDeadlineOrderError = if (rawWaktuBukaError == null && rawDeadlineFormatError == null) {
        FormValidation.validateDateTimeRange(waktuBuka, deadlineAt)
    } else null
    val rawDeadlineError = rawDeadlineFormatError ?: rawDeadlineOrderError

    val judulError = if (judulTouched) rawJudulError else null
    val waktuBukaError = if (waktuBukaTouched || waktuBuka.isNotEmpty()) rawWaktuBukaError else null
    val deadlineError = if (deadlineTouched || deadlineAt.isNotEmpty() || rawDeadlineOrderError != null) {
        rawDeadlineError
    } else null

    val isFormValid = rawJudulError == null && rawWaktuBukaError == null && rawDeadlineError == null

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMessage != null) {
                    StatusBanner(message = errorMessage, isError = true)
                }

                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        judul = it
                        judulTouched = true
                    },
                    singleLine = true,
                    isError = judulError != null,
                    supportingText = if (judulError != null) {
                        { FieldSupportingText(errorText = judulError) }
                    } else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    label = { Text("Judul Tugas *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = instruksi,
                    onValueChange = { instruksi = it },
                    label = { Text("Instruksi Tugas (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = waktuBuka,
                    onValueChange = {
                        waktuBuka = it
                        waktuBukaTouched = true
                    },
                    singleLine = true,
                    isError = waktuBukaError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = waktuBukaError,
                            helperText = "Format: YYYY-MM-DD HH:MM:SS"
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    label = { Text("Waktu Buka *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deadlineAt,
                    onValueChange = {
                        deadlineAt = it
                        deadlineTouched = true
                    },
                    singleLine = true,
                    isError = deadlineError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = deadlineError,
                            helperText = "Harus setelah waktu buka (YYYY-MM-DD HH:MM:SS)"
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    label = { Text("Tenggat Waktu *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = isFormValid && !isSubmitting,
                onClick = {
                    judulTouched = true
                    waktuBukaTouched = true
                    deadlineTouched = true
                    if (isFormValid) {
                        onConfirm(judul.trim(), instruksi.trim(), waktuBuka.trim(), deadlineAt.trim())
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun SessionItemCard(
    session: ClassSessionDto,
    role: String,
    isSubmitting: Boolean,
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AttendanceModeBadge(modePresensi = session.modePresensi)
                    SessionOrTaskStatusBadge(status = session.status)
                }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Status Anda:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AttendanceStatusBadge(status = session.myAttendanceStatus)
                }
                if (session.status == "OPEN" && session.modePresensi == "MANDIRI" && session.myAttendanceStatus != "HADIR") {
                    Button(
                        onClick = onSelfCheckIn,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Presensi Mandiri (HADIR)")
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
    onConfirm: (Int, String, String, String, String, String, String) -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    val defaultDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    var pertemuanText by remember(initialSession, defaultPertemuanKe) {
        mutableStateOf((initialSession?.pertemuanKe ?: defaultPertemuanKe).toString())
    }
    var topik by remember(initialSession) { mutableStateOf(initialSession?.topik.orEmpty()) }
    var tanggal by remember(initialSession) {
        mutableStateOf(initialSession?.hariTanggal?.take(10) ?: defaultDate)
    }
    var jamBuka by remember(initialSession) { mutableStateOf(initialSession?.jamBuka ?: "08:00:00") }
    var jamTutup by remember(initialSession) { mutableStateOf(initialSession?.jamTutup ?: "10:00:00") }
    var modePresensi by remember(initialSession) {
        mutableStateOf(initialSession?.modePresensi ?: "MANDIRI")
    }
    var status by remember(initialSession) { mutableStateOf(initialSession?.status ?: "OPEN") }

    var pertemuanTouched by remember(initialSession) { mutableStateOf(false) }
    var topikTouched by remember(initialSession) { mutableStateOf(false) }
    var tanggalTouched by remember(initialSession) { mutableStateOf(false) }
    var jamBukaTouched by remember(initialSession) { mutableStateOf(false) }
    var jamTutupTouched by remember(initialSession) { mutableStateOf(false) }

    val rawPertemuanError = FormValidation.validatePertemuan(pertemuanText)
    val rawTopikError = FormValidation.validateRequired(topik, "Topik pertemuan")
    val rawTanggalError = FormValidation.validateDateYyyyMmDd(tanggal)
    val rawJamBukaError = FormValidation.validateTimeHhMmSs(jamBuka, "Jam buka")
    val rawJamTutupFormatError = FormValidation.validateTimeHhMmSs(jamTutup, "Jam tutup")
    val rawJamOrderError = if (rawJamBukaError == null && rawJamTutupFormatError == null) {
        FormValidation.validateTimeRange(jamBuka, jamTutup)
    } else null
    val rawJamTutupError = rawJamTutupFormatError ?: rawJamOrderError

    val pertemuanError = if (pertemuanTouched || pertemuanText.isNotEmpty()) rawPertemuanError else null
    val topikError = if (topikTouched) rawTopikError else null
    val tanggalError = if (tanggalTouched || tanggal.isNotEmpty()) rawTanggalError else null
    val jamBukaError = if (jamBukaTouched || jamBuka.isNotEmpty()) rawJamBukaError else null
    val jamTutupError = if (jamTutupTouched || jamTutup.isNotEmpty() || rawJamOrderError != null) {
        rawJamTutupError
    } else null

    val isFormValid = rawPertemuanError == null &&
        rawTopikError == null &&
        rawTanggalError == null &&
        rawJamBukaError == null &&
        rawJamTutupError == null

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMessage != null) {
                    StatusBanner(message = errorMessage, isError = true)
                }

                OutlinedTextField(
                    value = pertemuanText,
                    onValueChange = {
                        pertemuanText = it.filter { ch -> ch.isDigit() }
                        pertemuanTouched = true
                    },
                    singleLine = true,
                    isError = pertemuanError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = pertemuanError,
                            helperText = "Nomor pertemuan minimal 1"
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    label = { Text("Pertemuan Ke- *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topik,
                    onValueChange = {
                        topik = it
                        topikTouched = true
                    },
                    singleLine = true,
                    isError = topikError != null,
                    supportingText = if (topikError != null) {
                        { FieldSupportingText(errorText = topikError) }
                    } else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    label = { Text("Topik Pertemuan *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = {
                        tanggal = it
                        tanggalTouched = true
                    },
                    singleLine = true,
                    isError = tanggalError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = tanggalError,
                            helperText = "Format: YYYY-MM-DD"
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    label = { Text("Tanggal *") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jamBuka,
                        onValueChange = {
                            jamBuka = it
                            jamBukaTouched = true
                        },
                        singleLine = true,
                        isError = jamBukaError != null,
                        supportingText = {
                            FieldSupportingText(
                                errorText = jamBukaError,
                                helperText = "HH:MM:SS"
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                        label = { Text("Jam Buka *") }
                    )
                    OutlinedTextField(
                        value = jamTutup,
                        onValueChange = {
                            jamTutup = it
                            jamTutupTouched = true
                        },
                        singleLine = true,
                        isError = jamTutupError != null,
                        supportingText = {
                            FieldSupportingText(
                                errorText = jamTutupError,
                                helperText = "HH:MM:SS"
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.weight(1f),
                        label = { Text("Jam Tutup *") }
                    )
                }
                Text(
                    text = "Mode Presensi:",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = modePresensi == "MANDIRI",
                        onClick = { modePresensi = "MANDIRI" },
                        label = { Text("Presensi Mandiri") }
                    )
                    FilterChip(
                        selected = modePresensi == "ABSEN_PANGGIL",
                        onClick = { modePresensi = "ABSEN_PANGGIL" },
                        label = { Text("Absen Panggil") }
                    )
                }
                if (initialSession != null) {
                    Text(
                        text = "Status Sesi:",
                        style = MaterialTheme.typography.labelMedium
                    )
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
                enabled = isFormValid && !isSubmitting,
                onClick = {
                    pertemuanTouched = true
                    topikTouched = true
                    tanggalTouched = true
                    jamBukaTouched = true
                    jamTutupTouched = true
                    val ke = pertemuanText.toIntOrNull()
                    if (isFormValid && ke != null) {
                        onConfirm(
                            ke,
                            topik.trim(),
                            tanggal.trim(),
                            jamBuka.trim(),
                            jamTutup.trim(),
                            modePresensi,
                            status
                        )
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss
            ) {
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
