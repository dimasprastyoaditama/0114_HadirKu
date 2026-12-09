package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasihadirku.model.AttendanceItemDto
import com.example.aplikasihadirku.model.ClassSessionDto
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel
import com.example.aplikasihadirku.viewmodel.SessionViewModel

private val statusPresensiOptions = listOf("HADIR", "IZIN", "SAKIT", "ALPA")

@Composable
fun SessionDetailScreen(
    courseId: Int,
    sessionId: Int,
    role: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    val lifecycleOwner = LocalLifecycleOwner.current

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditSessionDialog by remember { mutableStateOf(false) }
    var selectedAttendanceTarget by remember { mutableStateOf<AttendanceItemDto?>(null) }

    LaunchedEffect(sessionId) {
        viewModel.clearMessages()
        viewModel.loadSessionAttendances(sessionId)
    }

    DisposableEffect(lifecycleOwner, sessionId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadSessionAttendances(sessionId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Sesi Pertemuan") },
            text = { Text("Yakin ingin menghapus sesi pertemuan ini beserta seluruh catatan kehadirannya?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteSession(courseId, sessionId) {
                            onNavigateBack()
                        }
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

    val activeSession = uiState.activeSession
    if (showEditSessionDialog && activeSession != null) {
        SessionFormDialog(
            title = "Ubah Sesi Pertemuan",
            initialSession = activeSession,
            defaultPertemuanKe = activeSession.pertemuanKe,
            onDismiss = { showEditSessionDialog = false },
            onConfirm = { pertemuanKe, topik, tanggal, jamBuka, jamTutup, modePresensi, status ->
                showEditSessionDialog = false
                viewModel.updateSession(
                    courseId = courseId,
                    sessionId = sessionId,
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

    selectedAttendanceTarget?.let { item ->
        ManualAttendanceDialog(
            item = item,
            onDismiss = { selectedAttendanceTarget = null },
            onSave = { status, catatan ->
                selectedAttendanceTarget = null
                viewModel.updateManualAttendance(
                    sessionId = sessionId,
                    mahasiswaId = item.mahasiswaId,
                    status = status,
                    catatan = catatan
                )
            }
        )
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Detail Presensi Sesi",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (role == "DOSEN" && activeSession != null) {
                        IconButton(onClick = { showEditSessionDialog = true }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah Sesi")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Sesi",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (uiState.isLoading && activeSession == null) {
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.errorMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = true) }
                }
                uiState.successMessage?.let { msg ->
                    item { StatusBanner(message = msg, isError = false) }
                }

                if (activeSession != null) {
                    item {
                        SessionSummaryCard(
                            session = activeSession,
                            role = role,
                            onSelfCheckIn = { viewModel.checkInSelf(courseId, sessionId) }
                        )
                    }
                }

                item {
                    Text(
                        text = "Daftar Kehadiran (${uiState.attendances.size} Mahasiswa)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (uiState.attendances.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada mahasiswa terdaftar di mata kuliah ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(uiState.attendances, key = { it.mahasiswaId }) { item ->
                        AttendanceRecordCard(
                            item = item,
                            canEdit = role == "DOSEN",
                            onQuickStatus = { newStatus ->
                                viewModel.updateManualAttendance(
                                    sessionId = sessionId,
                                    mahasiswaId = item.mahasiswaId,
                                    status = newStatus,
                                    catatan = item.catatan
                                )
                            },
                            onOpenDetailDialog = { selectedAttendanceTarget = item }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionSummaryCard(
    session: ClassSessionDto,
    role: String,
    onSelfCheckIn: () -> Unit
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pertemuan Ke-${session.pertemuanKe}",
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Tanggal: ${session.hariTanggal.take(10)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Waktu Presensi: ${session.jamBuka} - ${session.jamTutup}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (role == "MAHASISWA" && session.status == "OPEN" && session.modePresensi == "MANDIRI") {
                Button(
                    onClick = onSelfCheckIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text("Presensi Mandiri Sekarang (HADIR)")
                }
            }
        }
    }
}

@Composable
private fun AttendanceRecordCard(
    item: AttendanceItemDto,
    canEdit: Boolean,
    onQuickStatus: (String) -> Unit,
    onOpenDetailDialog: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.namaLengkap,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "NIM: ${item.nimNidn ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AssistChip(
                    onClick = { if (canEdit) onOpenDetailDialog() },
                    label = { Text(item.status, fontWeight = FontWeight.Bold) }
                )
            }

            item.catatan?.takeIf { it.isNotBlank() }?.let { note ->
                Text(
                    text = "Catatan: $note",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (canEdit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    statusPresensiOptions.forEach { st ->
                        FilterChip(
                            selected = item.status == st,
                            onClick = { onQuickStatus(st) },
                            label = { Text(st) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenDetailDialog,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ubah Status & Catatan")
                }
            }
        }
    }
}

@Composable
private fun ManualAttendanceDialog(
    item: AttendanceItemDto,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(item.status) }
    var catatan by remember { mutableStateOf(item.catatan.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Presensi: ${item.namaLengkap}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statusPresensiOptions.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st) }
                        )
                    }
                }
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Catatan (opsional, misal surat dokter/izin)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedStatus, catatan) }) {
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