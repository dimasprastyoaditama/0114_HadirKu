package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
    var linkInput by remember(assignmentId) { mutableStateOf("") }
    var catatanInput by remember(assignmentId) { mutableStateOf("") }
    var linkTouched by remember(assignmentId) { mutableStateOf(false) }

    val rawLinkError = FormValidation.validateSubmissionLink(linkInput)
    val linkError = if (linkTouched || linkInput.isNotEmpty()) rawLinkError else null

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
            onDismissRequest = { if (!uiState.isLoading) showDeleteDialog = false },
            title = { Text("Hapus Tugas") },
            text = { Text("Yakin ingin menghapus tugas ini beserta seluruh pengumpulan mahasiswa?") },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isLoading,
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
                TextButton(
                    enabled = !uiState.isLoading,
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    if (showEditDialog && assignment != null) {
        AssignmentFormDialog(
            title = "Ubah Tugas",
            initialAssignment = assignment,
            isSubmitting = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            onDismiss = {
                viewModel.clearMessages()
                showEditDialog = false
            },
            onConfirm = { judul, instruksi, waktuBuka, deadlineAt ->
                viewModel.updateAssignment(
                    courseId = courseId,
                    assignmentId = assignmentId,
                    judul = judul,
                    instruksi = instruksi,
                    waktuBuka = waktuBuka,
                    deadlineAt = deadlineAt,
                    onSuccess = { showEditDialog = false }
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
                        IconButton(onClick = {
                            viewModel.clearMessages()
                            showEditDialog = true
                        }) {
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
                if (!showEditDialog) {
                    uiState.errorMessage?.let { msg ->
                        item { StatusBanner(message = msg, isError = true) }
                    }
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
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pengumpulan Tugas",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        SubmissionStatusBadge(
                                            isSubmitted = assignment.mySubmission != null,
                                            isPastDeadline = assignment.isPastDeadline
                                        )
                                    }

                                    assignment.mySubmission?.let { sub ->
                                        Text(
                                            text = "Dikumpulkan pada: ${sub.submittedAt?.replace("T", " ")?.take(19) ?: "-"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    OutlinedTextField(
                                        value = linkInput,
                                        onValueChange = {
                                            linkInput = it
                                            linkTouched = true
                                            if (uiState.errorMessage != null) viewModel.clearMessages()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        enabled = !assignment.isPastDeadline && !uiState.isLoading,
                                        isError = !assignment.isPastDeadline && linkError != null,
                                        supportingText = if (!assignment.isPastDeadline) {
                                            {
                                                FieldSupportingText(
                                                    errorText = linkError,
                                                    helperText = "Wajib diawali http:// atau https://"
                                                )
                                            }
                                        } else null,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Uri,
                                            imeAction = ImeAction.Next
                                        ),
                                        placeholder = { Text("https://drive.google.com/...") },
                                        label = { Text("Tautan Google Drive / GitHub / Berkas *") }
                                    )

                                    OutlinedTextField(
                                        value = catatanInput,
                                        onValueChange = { catatanInput = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !assignment.isPastDeadline && !uiState.isLoading,
                                        label = { Text("Catatan Mahasiswa (opsional)") }
                                    )

                                    if (assignment.isPastDeadline) {
                                        Text(
                                            text = "Tenggat waktu pengumpulan sudah berakhir (CLOSED).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Medium
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                linkTouched = true
                                                if (rawLinkError == null) {
                                                    viewModel.submitAssignment(
                                                        assignmentId = assignmentId,
                                                        berkasAtauTautan = linkInput,
                                                        catatanMhs = catatanInput
                                                    )
                                                }
                                            },
                                            enabled = rawLinkError == null && !uiState.isLoading,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            if (uiState.isLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            } else {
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
                                HadirKuEmptyState(
                                    icon = Icons.Default.GroupOff,
                                    title = "Belum Ada Peserta Kelas",
                                    description = "Belum ada mahasiswa yang terdaftar pada mata kuliah ini."
                                )
                            }
                        } else {
                            items(submissions, key = { it.mahasiswaId }) { sub ->
                                StudentSubmissionCard(
                                    submission = sub,
                                    isPastDeadline = assignment.isPastDeadline
                                )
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
                SessionOrTaskStatusBadge(status = assignment.status)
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
                text = "Tenggat Waktu: ${assignment.deadlineAt.replace("T", " ").take(19)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StudentSubmissionCard(
    submission: AssignmentSubmissionDto,
    isPastDeadline: Boolean
) {
    val isSubmitted = submission.id > 0 && submission.berkasAtauTautan.isNotBlank()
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
                SubmissionStatusBadge(
                    isSubmitted = isSubmitted,
                    isPastDeadline = isPastDeadline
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
