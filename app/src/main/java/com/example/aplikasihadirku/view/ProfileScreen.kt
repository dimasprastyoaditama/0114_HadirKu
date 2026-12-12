package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val session by viewModel.sessionState.collectAsState()
    val uiState = viewModel.uiState

    var namaLengkap by rememberSaveable { mutableStateOf("") }
    var nimNidn by rememberSaveable { mutableStateOf("") }
    var prodi by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isInitialized by rememberSaveable { mutableStateOf(false) }

    var namaTouched by rememberSaveable { mutableStateOf(false) }
    var nimTouched by rememberSaveable { mutableStateOf(false) }
    var prodiTouched by rememberSaveable { mutableStateOf(false) }
    var passwordTouched by rememberSaveable { mutableStateOf(false) }

    val idLabel = if (session.role == "DOSEN") "NIDN" else "NIM"
    val rawNamaError = FormValidation.validatePersonName(namaLengkap)
    val rawNimError = FormValidation.validateNimNidn(nimNidn, idLabel)
    val rawProdiError = FormValidation.validateRequired(prodi, "Program studi")
    val rawPasswordError = FormValidation.validatePassword(newPassword, required = false)

    val namaError = if (namaTouched || namaLengkap.isNotEmpty()) rawNamaError else null
    val nimError = if (nimTouched || nimNidn.isNotEmpty()) rawNimError else null
    val prodiError = if (prodiTouched) rawProdiError else null
    val passwordError = if (passwordTouched || newPassword.isNotEmpty()) rawPasswordError else null

    val isFormValid = rawNamaError == null &&
        rawNimError == null &&
        rawProdiError == null &&
        rawPasswordError == null

    LaunchedEffect(Unit) {
        viewModel.clearMessages()
        viewModel.refreshProfile()
    }

    LaunchedEffect(session) {
        if (!isInitialized && session.email.isNotBlank()) {
            namaLengkap = session.namaLengkap
            nimNidn = session.nimNidn
            prodi = session.prodi
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            newPassword = ""
            passwordTouched = false
        }
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Profil Saya",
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = session.email.ifBlank { "-" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Peran: ${formatRoleLabel(session.role)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            uiState.errorMessage?.let { message ->
                StatusBanner(message = message, isError = true)
            }

            uiState.successMessage?.let { message ->
                StatusBanner(message = message, isError = false)
            }

            OutlinedTextField(
                value = namaLengkap,
                onValueChange = {
                    namaLengkap = it
                    namaTouched = true
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        viewModel.clearMessages()
                    }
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
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        viewModel.clearMessages()
                    }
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
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        viewModel.clearMessages()
                    }
                },
                label = { Text("Program Studi *") },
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
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    passwordTouched = true
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        viewModel.clearMessages()
                    }
                },
                label = { Text("Kata Sandi Baru (opsional)") },
                placeholder = { Text("Kosongkan jika tidak ingin mengubah") },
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
                        helperText = "Jika diisi, kata sandi minimal 6 karakter"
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

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    namaTouched = true
                    nimTouched = true
                    prodiTouched = true
                    passwordTouched = true
                    if (isFormValid) {
                        viewModel.updateProfile(
                            namaLengkap = namaLengkap,
                            nimNidn = nimNidn,
                            prodi = prodi,
                            newPassword = newPassword.ifBlank { null }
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
                    Text("Simpan Perubahan")
                }
            }

            OutlinedButton(
                onClick = { viewModel.logout(onLoggedOut) },
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar Akun")
            }
        }
    }
}
