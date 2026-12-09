package com.example.aplikasihadirku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplikasihadirku.local.TokenManager
import com.example.aplikasihadirku.uicontroller.route.DestinasiAssignmentDetail
import com.example.aplikasihadirku.uicontroller.route.DestinasiCourseCreate
import com.example.aplikasihadirku.uicontroller.route.DestinasiCourseDetail
import com.example.aplikasihadirku.uicontroller.route.DestinasiCourseEdit
import com.example.aplikasihadirku.uicontroller.route.DestinasiCourseForm
import com.example.aplikasihadirku.uicontroller.route.DestinasiCourses
import com.example.aplikasihadirku.uicontroller.route.DestinasiHome
import com.example.aplikasihadirku.uicontroller.route.DestinasiLogin
import com.example.aplikasihadirku.uicontroller.route.DestinasiProfile
import com.example.aplikasihadirku.uicontroller.route.DestinasiRegister
import com.example.aplikasihadirku.uicontroller.route.DestinasiSessionDetail
import com.example.aplikasihadirku.uicontroller.route.DestinasiStudents
import com.example.aplikasihadirku.view.AssignmentDetailScreen
import com.example.aplikasihadirku.view.CourseDetailScreen
import com.example.aplikasihadirku.view.CourseFormScreen
import com.example.aplikasihadirku.view.CoursesScreen
import com.example.aplikasihadirku.view.HomeScreen
import com.example.aplikasihadirku.view.LoginScreen
import com.example.aplikasihadirku.view.ProfileScreen
import com.example.aplikasihadirku.view.RegisterScreen
import com.example.aplikasihadirku.view.SessionDetailScreen
import com.example.aplikasihadirku.view.StudentsScreen

@Composable
fun PengelolaHalaman(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context.applicationContext) }
    val session by tokenManager.sessionFlow.collectAsState(initial = null)

    LaunchedEffect(session?.accessToken) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (session != null && session!!.accessToken.isBlank()) {
            if (currentRoute != null &&
                currentRoute != DestinasiLogin.route &&
                currentRoute != DestinasiRegister.route
            ) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        composable(route = DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(route = DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = DestinasiHome.route) {
            HomeScreen(
                namaUser = session?.namaLengkap ?: "Pengguna",
                role = session?.role ?: "MAHASISWA",
                onNavigateToCourses = {
                    navController.navigate(DestinasiCourses.route)
                },
                onNavigateToProfile = {
                    navController.navigate(DestinasiProfile.route)
                },
                onNavigateToStudents = {
                    navController.navigate(DestinasiStudents.route)
                }
            )
        }

        composable(route = DestinasiProfile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(route = DestinasiStudents.route) {
            StudentsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(route = DestinasiCourses.route) {
            CoursesScreen(
                role = session?.role ?: "MAHASISWA",
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCourseForm = {
                    navController.navigate(DestinasiCourseForm.route)
                },
                onNavigateToCourseDetail = { courseId ->
                    navController.navigate("${DestinasiCourseDetail.route}/$courseId")
                }
            )
        }

        composable(route = DestinasiCourseForm.route) {
            CourseFormScreen(
                courseId = null,
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = { navController.popBackStack() }
            )
        }

        composable(route = DestinasiCourseCreate.route) {
            CourseFormScreen(
                courseId = null,
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiCourseEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiCourseEdit.courseIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt(DestinasiCourseEdit.courseIdArg) ?: 0
            CourseFormScreen(
                courseId = courseId,
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiCourseDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiCourseDetail.courseIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt(DestinasiCourseDetail.courseIdArg) ?: 0
            CourseDetailScreen(
                courseId = courseId,
                role = session?.role ?: "MAHASISWA",
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate("${DestinasiCourseEdit.route}/$id")
                },
                onNavigateToSessionDetail = { cId, sId ->
                    navController.navigate("${DestinasiSessionDetail.route}/$cId/$sId")
                },
                onNavigateToAssignmentDetail = { cId, aId ->
                    navController.navigate("${DestinasiAssignmentDetail.route}/$cId/$aId")
                }
            )
        }

        composable(
            route = DestinasiSessionDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiSessionDetail.courseIdArg) { type = NavType.IntType },
                navArgument(DestinasiSessionDetail.sessionIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt(DestinasiSessionDetail.courseIdArg) ?: 0
            val sessionId = backStackEntry.arguments?.getInt(DestinasiSessionDetail.sessionIdArg) ?: 0
            SessionDetailScreen(
                courseId = courseId,
                sessionId = sessionId,
                role = session?.role ?: "MAHASISWA",
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiAssignmentDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiAssignmentDetail.courseIdArg) { type = NavType.IntType },
                navArgument(DestinasiAssignmentDetail.assignmentIdArg) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt(DestinasiAssignmentDetail.courseIdArg) ?: 0
            val assignmentId = backStackEntry.arguments?.getInt(DestinasiAssignmentDetail.assignmentIdArg) ?: 0
            AssignmentDetailScreen(
                courseId = courseId,
                assignmentId = assignmentId,
                role = session?.role ?: "MAHASISWA",
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}