package com.example.aplikasihadirku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasihadirku.viewmodel.CourseViewModel
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel

@Composable
fun CourseFormScreen(
    courseId: Int?,
    onNavigateBack: () -> Unit,
    onSavedSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CourseViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = courseId != null

    var kodeMk by remember { mutableStateOf("") }
    var namaMk by remember { mutableStateOf("") }
    var sksText by remember { mutableStateOf("2") }
    var semester by remember { mutableStateOf("Ganjil 2026/2027") }
    var ruang by remember { mutableStateOf("") }
    var jadwalHariJam by remember { mutableStateOf("") }
    var isInitialized by remember(courseId) { mutableStateOf(courseId == null) }

    LaunchedEffect(courseId) {
        viewModel.clearMessages()
        if (courseId != null) {
            viewModel.loadCourseDetail(courseId)
        }
    }

    LaunchedEffect(uiState.selectedCourse, courseId) {
        val course = uiState.selectedCourse
        if (courseId != null && course != null && course.id == courseId && !isInitialized) {
            kodeMk = course.kodeMk
            namaMk = course.namaMk
            sksText = course.sks.toString()
            semester = course.semester
            ruang = course.ruang.orEmpty()
            jadwalHariJam = course.jadwalHariJam.orEmpty()
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.actionCompleted) {
        if (uiState.actionCompleted) {
            viewModel.clearMessages()
            onSavedSuccess()
        }
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = if (isEditMode) "Ubah Mata Kuliah" else "Tambah Mata Kuliah",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (isEditMode && uiState.isLoadingDetail && !isInitialized) {
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.errorMessage != null) {
                    StatusBanner(message = uiState.errorMessage!!, isError = true)
                }

                OutlinedTextField(
                    value = kodeMk,
                    onValueChange = { kodeMk = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Kode Mata Kuliah *") }
                )

                OutlinedTextField(
                    value = namaMk,
                    onValueChange = { namaMk = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Nama Mata Kuliah *") }
                )

                OutlinedTextField(
                    value = sksText,
                    onValueChange = { sksText = it.filter { ch -> ch.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Jumlah SKS *") }
                )

                OutlinedTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Semester *") }
                )

                OutlinedTextField(
                    value = ruang,
                    onValueChange = { ruang = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Ruang (opsional)") }
                )

                OutlinedTextField(
                    value = jadwalHariJam,
                    onValueChange = { jadwalHariJam = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Jadwal Hari & Jam (opsional)") }
                )

                Button(
                    onClick = {
                        val parsedSks = sksText.toIntOrNull() ?: 0
                        viewModel.saveCourse(
                            courseId = courseId,
                            kodeMk = kodeMk,
                            namaMk = namaMk,
                            sks = parsedSks,
                            semester = semester,
                            ruang = ruang,
                            jadwalHariJam = jadwalHariJam
                        )
                    },
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(if (isEditMode) "Simpan Perubahan" else "Simpan Mata Kuliah")
                    }
                }
            }
        }
    }
}