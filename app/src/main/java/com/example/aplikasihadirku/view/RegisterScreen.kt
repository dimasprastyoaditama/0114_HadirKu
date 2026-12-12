package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasihadirku.viewmodel.AuthViewModel
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    var namaLengkap by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var nimNidn by rememberSaveable { mutableStateOf("") }
    var prodi by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("MAHASISWA") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var namaTouched by rememberSaveable { mutableStateOf(false) }
    var nimTouched by rememberSaveable { mutableStateOf(false) }
    var prodiTouched by rememberSaveable { mutableStateOf(false) }
    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var passwordTouched by rememberSaveable { mutableStateOf(false) }

    val idLabel = if (role == "MAHASISWA") "NIM" else "NIDN"
    val rawNamaError = FormValidation.validatePersonName(namaLengkap)
    val rawNimError = FormValidation.validateNimNidn(nimNidn, idLabel)
    val rawProdiError = FormValidation.validateRequired(prodi, "Program studi")
    val rawEmailError = FormValidation.validateAcademicEmail(email)
    val rawPasswordError = FormValidation.validatePassword(password, required = true)

    val namaError = if (namaTouched || namaLengkap.isNotEmpty()) rawNamaError else null
    val nimError = if (nimTouched || nimNidn.isNotEmpty()) rawNimError else null
    val prodiError = if (prodiTouched) rawProdiError else null
    val emailError = if (emailTouched || email.isNotEmpty()) rawEmailError else null
    val passwordError = if (passwordTouched || password.isNotEmpty()) rawPasswordError else null

    val isFormValid = rawNamaError == null &&
        rawNimError == null &&
        rawProdiError == null &&
        rawEmailError == null &&
        rawPasswordError == null

    LaunchedEffect(uiState.isAuthSuccess) {
        if (uiState.isAuthSuccess) {
            viewModel.clearMessages()
            onRegisterSuccess()
        }
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Daftar Akun",
                canNavigateBack = true,
                onNavigateUp = {
                    viewModel.clearMessages()
                    onNavigateBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Buat Akun Baru",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            uiState.errorMessage?.let { message ->
                StatusBanner(
                    message = message,
                    isError = true
                )
            }

            Text(
                text = "Pilih Peran:",
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = role == "MAHASISWA",
                    onClick = { role = "MAHASISWA" },
                    label = { Text("Mahasiswa") }
                )
                FilterChip(
                    selected = role == "DOSEN",
                    onClick = { role = "DOSEN" },
                    label = { Text("Dosen") }
                )
            }

            OutlinedTextField(
                value = namaLengkap,
                onValueChange = {
                    namaLengkap = it
                    namaTouched = true
                    if (uiState.errorMessage != null) viewModel.clearMessages()
                },
                label = { Text("Nama Lengkap *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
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
                value = nimNidn,
                onValueChange = {
                    nimNidn = it
                    nimTouched = true
                    if (uiState.errorMessage != null) viewModel.clearMessages()
                },
                label = { Text("$idLabel *") },
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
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
                    if (uiState.errorMessage != null) viewModel.clearMessages()
                },
                label = { Text("Program Studi *") },
                placeholder = { Text("Contoh: Teknologi Informasi") },
                leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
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
                    if (uiState.errorMessage != null) viewModel.clearMessages()
                },
                label = { Text("Email Akademik (*.ac.id) *") },
                placeholder = { Text("nama@kampus.ac.id") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                isError = emailError != null,
                supportingText = {
                    FieldSupportingText(
                        errorText = emailError,
                        helperText = "Wajib menggunakan domain akademik (*.ac.id)"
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
                    if (uiState.errorMessage != null) viewModel.clearMessages()
                },
                label = { Text("Kata Sandi *") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                        )
                    }
                },
                isError = passwordError != null,
                supportingText = {
                    FieldSupportingText(
                        errorText = passwordError,
                        helperText = "Minimal 6 karakter"
                    )
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    namaTouched = true
                    nimTouched = true
                    prodiTouched = true
                    emailTouched = true
                    passwordTouched = true
                    if (isFormValid) {
                        viewModel.register(
                            namaLengkap = namaLengkap.trim(),
                            email = email.trim(),
                            nimNidn = nimNidn.trim(),
                            prodi = prodi.trim(),
                            role = role,
                            password = password
                        )
                    }
                },
                enabled = isFormValid && !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Daftar")
                }
            }

            TextButton(
                onClick = {
                    viewModel.clearMessages()
                    onNavigateBack()
                },
                enabled = !uiState.isLoading,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }
}
