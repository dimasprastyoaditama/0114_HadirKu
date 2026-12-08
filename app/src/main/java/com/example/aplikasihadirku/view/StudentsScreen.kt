package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasihadirku.model.UserDto
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel
import com.example.aplikasihadirku.viewmodel.StudentViewModel

@Composable
fun StudentsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudentViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    var showFormDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<UserDto?>(null) }
    var deletingStudent by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadStudents()
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Data Mahasiswa",
                canNavigateBack = true,
                onNavigateUp = {
                    viewModel.clearMessages()
                    onNavigateBack()
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingStudent = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Mahasiswa")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                label = { Text("Cari nama atau NIM mahasiswa") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.errorMessage?.let { message ->
                StatusBanner(message = message, isError = true)
            }
            uiState.successMessage?.let { message ->
                StatusBanner(message = message, isError = false)
            }

            if (uiState.isLoading && uiState.students.isEmpty()) {
                LoadingScreen()
            } else if (uiState.students.isEmpty()) {
                Text(
                    text = "Belum ada data mahasiswa terdaftar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.students, key = { it.id }) { student ->
                        StudentItemCard(
                            student = student,
                            onEdit = {
                                editingStudent = student
                                showFormDialog = true
                            },
                            onDelete = {
                                deletingStudent = student
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        StudentFormDialog(
            student = editingStudent,
            onDismiss = { showFormDialog = false },
            onConfirm = { nama, email, nim, prodi, password ->
                if (editingStudent == null) {
                    viewModel.createStudent(nama, email, nim, prodi, password) {
                        showFormDialog = false
                    }
                } else {
                    viewModel.updateStudent(
                        id = editingStudent!!.id,
                        namaLengkap = nama,
                        email = email,
                        nimNidn = nim,
                        prodi = prodi,
                        newPassword = password.ifBlank { null }
                    ) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    deletingStudent?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingStudent = null },
            title = { Text("Hapus Mahasiswa") },
            text = { Text("Yakin ingin menghapus akun ${target.namaLengkap} (${target.nimNidn})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteStudent(target.id) {
                            deletingStudent = null
                        }
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStudent = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun StudentItemCard(
    student: UserDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = student.namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "NIM: ${student.nimNidn} • ${student.prodi ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = student.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah Mahasiswa")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Mahasiswa",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentFormDialog(
    student: UserDto?,
    onDismiss: () -> Unit,
    onConfirm: (nama: String, email: String, nim: String, prodi: String, password: String) -> Unit
) {
    var nama by remember { mutableStateOf(student?.namaLengkap ?: "") }
    var email by remember { mutableStateOf(student?.email ?: "") }
    var nim by remember { mutableStateOf(student?.nimNidn ?: "") }
    var prodi by remember { mutableStateOf(student?.prodi ?: "") }
    var password by remember { mutableStateOf("") }

    val isValid = nama.isNotBlank() &&
            email.isNotBlank() &&
            nim.isNotBlank() &&
            prodi.isNotBlank() &&
            (student != null || password.length >= 6)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (student == null) "Tambah Mahasiswa" else "Ubah Data Mahasiswa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nim,
                    onValueChange = { nim = it },
                    label = { Text("NIM") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prodi,
                    onValueChange = { prodi = it },
                    label = { Text("Program Studi") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Akademik") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(if (student == null) "Kata Sandi (min. 6 karakter)" else "Kata Sandi Baru (opsional)")
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(nama.trim(), email.trim(), nim.trim(), prodi.trim(), password) },
                enabled = isValid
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