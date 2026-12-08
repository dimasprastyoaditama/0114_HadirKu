package com.example.aplikasihadirku.uicontroller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aplikasihadirku.view.HadirKuTopBar
import com.example.aplikasihadirku.view.LoginScreen
import com.example.aplikasihadirku.view.ProfileScreen
import com.example.aplikasihadirku.view.RegisterScreen
import com.example.aplikasihadirku.view.StudentsScreen
import com.example.aplikasihadirku.viewmodel.AuthViewModel
import com.example.aplikasihadirku.viewmodel.PenyediaViewModel

@Composable
fun PengelolaHalaman(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val session by authViewModel.sessionState.collectAsState()
    val startDestination = if (session.isLoggedIn) "home" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = "login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                },
                viewModel = authViewModel
            )
        }

        composable(route = "register") {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                viewModel = authViewModel
            )
        }

        composable(route = "home") {
            DashboardSementaraScreen(
                namaUser = session.namaLengkap,
                role = session.role,
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToStudents = { navController.navigate("students") }
            )
        }

        composable(route = "profile") {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                viewModel = authViewModel
            )
        }

        composable(route = "students") {
            StudentsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun DashboardSementaraScreen(
    namaUser: String,
    role: String,
    onNavigateToProfile: () -> Unit,
    onNavigateToStudents: () -> Unit
) {
    Scaffold(
        topBar = {
            HadirKuTopBar(
                title = "Beranda HadirKu",
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Halo, ${namaUser.ifBlank { "Pengguna" }}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Peran aktif: ${role.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onNavigateToProfile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Profil Saya")
            }

            if (role == "DOSEN") {
                OutlinedButton(
                    onClick = onNavigateToStudents,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kelola Data Mahasiswa")
                }
            }
        }
    }
}