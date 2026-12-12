package com.example.aplikasihadirku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasihadirku.model.CourseDto
import com.example.aplikasihadirku.viewmodel.CourseViewModel
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel

private val semesterOptions = listOf(
    "" to "Semua Semester",
    "Ganjil 2026/2027" to "Ganjil 2026/2027",
    "Genap 2026/2027" to "Genap 2026/2027",
    "Ganjil 2025/2026" to "Ganjil 2025/2026",
    "Genap 2025/2026" to "Genap 2025/2026"
)

@Composable
fun CoursesScreen(
    role: String,
    onNavigateBack: () -> Unit,
    onNavigateToCourseForm: () -> Unit,
    onNavigateToCourseDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CourseViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.loadCourses()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadCourses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Mata Kuliah",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            if (role == "DOSEN") {
                FloatingActionButton(onClick = onNavigateToCourseForm) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Mata Kuliah"
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = {
                    viewModel.updateSearchQuery(it)
                    viewModel.loadCourses(search = it.trim().ifBlank { null })
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Cari kode, nama mata kuliah, atau ruang") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.updateSearchQuery("")
                            viewModel.loadCourses(search = null)
                        }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                }
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(semesterOptions, key = { it.first }) { (value, label) ->
                    FilterChip(
                        selected = uiState.selectedSemester == value,
                        onClick = { viewModel.updateSelectedSemester(value) },
                        label = { Text(label) }
                    )
                }
            }

            if (uiState.errorMessage != null) {
                StatusBanner(message = uiState.errorMessage!!, isError = true)
            }

            if (uiState.isLoadingList && uiState.courses.isEmpty()) {
                LoadingScreen()
            } else if (uiState.courses.isEmpty()) {
                val hasFilter = uiState.searchQuery.isNotBlank() || uiState.selectedSemester.isNotBlank()
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    HadirKuEmptyState(
                        icon = if (hasFilter) Icons.Default.SearchOff else Icons.AutoMirrored.Filled.MenuBook,
                        title = if (hasFilter) {
                            "Mata Kuliah Tidak Ditemukan"
                        } else {
                            "Belum Ada Mata Kuliah"
                        },
                        description = when {
                            hasFilter -> "Tidak ada mata kuliah yang sesuai dengan pencarian atau filter semester."
                            role == "DOSEN" -> "Anda belum membuat mata kuliah. Tekan tombol di bawah untuk menambahkan mata kuliah baru."
                            else -> "Anda belum terdaftar pada mata kuliah mana pun. Hubungi dosen pengampu untuk pendaftaran kelas."
                        },
                        actionLabel = if (!hasFilter && role == "DOSEN") "Tambah Mata Kuliah" else null,
                        onActionClick = if (!hasFilter && role == "DOSEN") onNavigateToCourseForm else null
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.courses, key = { it.id }) { course ->
                        CourseItemCard(
                            course = course,
                            onClick = { onNavigateToCourseDetail(course.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseItemCard(
    course: CourseDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    text = "${course.kodeMk} • ${course.sks} SKS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                StatusBadge(
                    text = course.semester,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Text(
                text = course.namaMk,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            course.namaDosen?.takeIf { it.isNotBlank() }?.let { dosen ->
                Text(
                    text = "Dosen: $dosen",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ruang: ${course.ruang?.ifBlank { "-" } ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${course.totalMahasiswa} Mahasiswa",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            course.jadwalHariJam?.takeIf { it.isNotBlank() }?.let { jadwal ->
                Text(
                    text = "Jadwal: $jadwal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
