package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardCapitalization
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
                    viewModel.clearMessages()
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
                label = { Text("Cari nama, NIM, atau email mahasiswa") },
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
                val isSearching = uiState.searchQuery.isNotBlank()
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    HadirKuEmptyState(
                        icon = if (isSearching) Icons.Default.PersonSearch else Icons.Default.Groups,
                        title = if (isSearching) {
                            "Mahasiswa Tidak Ditemukan"
                        } else {
                            "Belum Ada Data Mahasiswa"
                        },
                        description = if (isSearching) {
                            "Tidak ada mahasiswa yang cocok dengan kata kunci \"${uiState.searchQuery.trim()}\"."
                        } else {
                            "Belum ada akun mahasiswa terdaftar. Tambahkan akun mahasiswa baru melalui tombol di bawah."
                        },
                        actionLabel = if (!isSearching) "Tambah Mahasiswa" else null,
                        onActionClick = if (!isSearching) {
                            {
                                viewModel.clearMessages()
                                editingStudent = null
                                showFormDialog = true
                            }
                        } else null
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.students, key = { it.id }) { student ->
                        StudentItemCard(
                            student = student,
                            onEdit = {
                                viewModel.clearMessages()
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
            isSubmitting = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            onDismiss = {
                viewModel.clearMessages()
                showFormDialog = false
            },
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
            onDismissRequest = { if (!uiState.isLoading) deletingStudent = null },
            title = { Text("Hapus Mahasiswa") },
            text = { Text("Yakin ingin menghapus akun ${target.namaLengkap} (${target.nimNidn})?") },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isLoading,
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
                TextButton(
                    enabled = !uiState.isLoading,
                    onClick = { deletingStudent = null }
                ) {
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
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (nama: String, email: String, nim: String, prodi: String, password: String) -> Unit
) {
    var nama by remember(student) { mutableStateOf(student?.namaLengkap ?: "") }
    var email by remember(student) { mutableStateOf(student?.email ?: "") }
    var nim by remember(student) { mutableStateOf(student?.nimNidn ?: "") }
    var prodi by remember(student) { mutableStateOf(student?.prodi ?: "") }
    var password by remember(student) { mutableStateOf("") }

    var namaTouched by remember(student) { mutableStateOf(false) }
    var nimTouched by remember(student) { mutableStateOf(false) }
    var prodiTouched by remember(student) { mutableStateOf(false) }
    var emailTouched by remember(student) { mutableStateOf(false) }
    var passwordTouched by remember(student) { mutableStateOf(false) }

    val rawNamaError = FormValidation.validatePersonName(nama)
    val rawNimError = FormValidation.validateNimNidn(nim, "NIM")
    val rawProdiError = FormValidation.validateRequired(prodi, "Program studi")
    val rawEmailError = FormValidation.validateAcademicEmail(email)
    val rawPasswordError = FormValidation.validatePassword(password, required = student == null)

    val namaError = if (namaTouched || nama.isNotEmpty()) rawNamaError else null
    val nimError = if (nimTouched || nim.isNotEmpty()) rawNimError else null
    val prodiError = if (prodiTouched) rawProdiError else null
    val emailError = if (emailTouched || email.isNotEmpty()) rawEmailError else null
    val passwordError = if (passwordTouched || password.isNotEmpty()) rawPasswordError else null

    val isValid = rawNamaError == null &&
        rawNimError == null &&
        rawProdiError == null &&
        rawEmailError == null &&
        rawPasswordError == null

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text(if (student == null) "Tambah Mahasiswa" else "Ubah Data Mahasiswa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMessage != null) {
                    StatusBanner(message = errorMessage, isError = true)
                }

                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        namaTouched = true
                    },
                    label = { Text("Nama Lengkap *") },
                    isError = namaError != null,
                    supportingText = if (namaError != null) {
                        { FieldSupportingText(errorText = namaError) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nim,
                    onValueChange = {
                        nim = it
                        nimTouched = true
                    },
                    label = { Text("NIM *") },
                    isError = nimError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = nimError,
                            helperText = "Hanya boleh berisi angka"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prodi,
                    onValueChange = {
                        prodi = it
                        prodiTouched = true
                    },
                    label = { Text("Program Studi *") },
                    isError = prodiError != null,
                    supportingText = if (prodiError != null) {
                        { FieldSupportingText(errorText = prodiError) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailTouched = true
                    },
                    label = { Text("Email Akademik (*.ac.id) *") },
                    placeholder = { Text("nama@kampus.ac.id") },
                    isError = emailError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = emailError,
                            helperText = "Wajib domain *.ac.id"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordTouched = true
                    },
                    label = {
                        Text(if (student == null) "Kata Sandi *" else "Kata Sandi Baru (opsional)")
                    },
                    isError = passwordError != null,
                    supportingText = {
                        FieldSupportingText(
                            errorText = passwordError,
                            helperText = "Minimal 6 karakter"
                        )
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    namaTouched = true
                    nimTouched = true
                    prodiTouched = true
                    emailTouched = true
                    passwordTouched = true
                    if (isValid) {
                        onConfirm(nama.trim(), email.trim(), nim.trim(), prodi.trim(), password)
                    }
                },
                enabled = isValid && !isSubmitting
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
