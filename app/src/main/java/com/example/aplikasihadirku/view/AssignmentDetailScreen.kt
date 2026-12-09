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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.aplikasihadirku.model.AssignmentDto
import com.example.aplikasihadirku.model.AssignmentSubmissionDto
import com.example.aplikasihadirku.viewmodel.AssignmentViewModel
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel

@Composable
fun AssignmentDetailScreen(
    courseId: Int,
    assignmentId: Int,
    role: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AssignmentViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    val lifecycleOwner = LocalLifecycleOwner.current

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var linkInput by remember { mutableStateOf("") }
    var catatanInput by remember { mutableStateOf("") }

    LaunchedEffect(assignmentId) {
        viewModel.clearMessages()
        viewModel.loadAssignmentDetail(assignmentId)
    }

    val assignment = uiState.selectedAssignment
    LaunchedEffect(assignment?.mySubmission) {
        assignment?.mySubmission?.let { sub ->
            if (linkInput.isBlank()) linkInput = sub.berkasAtauTautan
            if (catatanInput.isBlank()) catatanInput = sub.catatanMhs.orEmpty()
        }
    }

    DisposableEffect(lifecycleOwner, assignmentId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadAssignmentDetail(assignmentId)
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
            title = { Text("Hapus Tugas") },
            text = { Text("Yakin ingin menghapus tugas ini beserta seluruh pengumpulan mahasiswa?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteAssignment(courseId, assignmentId) {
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

    if (showEditDialog && assignment != null) {
        AssignmentFormDialog(
            title = "Ubah Tugas",
            initialAssignment = assignment,
            onDismiss = { showEditDialog = false },
            onConfirm = { judul, instruksi, waktuBuka, deadlineAt ->
                showEditDialog = false
                viewModel.updateAssignment(
                    courseId = courseId,
                    assignmentId = assignmentId,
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
                title = "Detail Tugas",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (role == "DOSEN" && assignment != null) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah Tugas")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Tugas",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (uiState.isLoading && assignment == null) {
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

                if (assignment != null) {
                    item {
                        AssignmentInfoCard(assignment = assignment)
                    }

                    if (role == "MAHASISWA") {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Pengumpulan Tugas",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    assignment.mySubmission?.let { sub ->
                                        Text(
                                            text = "Status: Sudah dikumpulkan (${sub.submittedAt ?: "-"})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    OutlinedTextField(
                                        value = linkInput,
                                        onValueChange = { linkInput = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        enabled = !assignment.isPastDeadline,
                                        label = { Text("Tautan Google Drive / GitHub / Berkas") }
                                    )

                                    OutlinedTextField(
                                        value = catatanInput,
                                        onValueChange = { catatanInput = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !assignment.isPastDeadline,
                                        label = { Text("Catatan Mahasiswa (opsional)") }
                                    )

                                    if (assignment.isPastDeadline) {
                                        Text(
                                            text = "Tenggat waktu pengumpulan sudah berakhir (CLOSED).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                viewModel.submitAssignment(
                                                    assignmentId = assignmentId,
                                                    berkasAtauTautan = linkInput,
                                                    catatanMhs = catatanInput
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                if (assignment.mySubmission != null) {
                                                    "Perbarui Pengumpulan Tugas"
                                                } else {
                                                    "Kumpulkan Tugas"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val submissions = assignment.submissions.orEmpty()
                        val submittedCount = submissions.count { it.id > 0 }
                        item {
                            Text(
                                text = "Daftar Pengumpulan ($submittedCount/${submissions.size} Mahasiswa)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (submissions.isEmpty()) {
                            item {
                                Text(
                                    text = "Belum ada mahasiswa terdaftar pada mata kuliah ini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(submissions, key = { it.mahasiswaId }) { sub ->
                                StudentSubmissionCard(submission = sub)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssignmentInfoCard(assignment: AssignmentDto) {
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
                    text = "Tugas Kuliah",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                AssistChip(
                    onClick = {},
                    label = { Text(assignment.status, fontWeight = FontWeight.Bold) }
                )
            }
            Text(
                text = assignment.judul,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Instruksi: ${assignment.instruksi?.ifBlank { "-" } ?: "-"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Waktu Buka: ${assignment.waktuBuka.replace("T", " ").take(19)}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Tenggat (Deadline): ${assignment.deadlineAt.replace("T", " ").take(19)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StudentSubmissionCard(submission: AssignmentSubmissionDto) {
    val isSubmitted = submission.id > 0 && submission.berkasAtauTautan.isNotBlank()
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = submission.namaLengkap ?: "Mahasiswa",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "NIM: ${submission.nimNidn ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = if (isSubmitted) "DIKUMPULKAN" else "BELUM",
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            if (isSubmitted) {
                Text(
                    text = "Tautan/Berkas: ${submission.berkasAtauTautan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                submission.catatanMhs?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(
                        text = "Catatan: $note",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                submission.submittedAt?.let { time ->
                    Text(
                        text = "Waktu Kumpul: ${time.replace("T", " ").take(19)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}