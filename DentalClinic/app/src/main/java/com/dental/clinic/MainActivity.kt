package com.dental.clinic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.*
import androidx.navigation.compose.*
import com.dental.clinic.ui.screens.*
import com.dental.clinic.ui.theme.DentalClinicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DentalClinicTheme {
                DentalApp()
            }
        }
    }
}

// ══════════════════════════════════════════════
//  Маршруты навигации
// ══════════════════════════════════════════════

sealed class Screen(val route: String) {
    object Home         : Screen("home")
    object Doctors      : Screen("doctors")
    object DoctorProfile: Screen("doctor/{doctorId}") {
        fun createRoute(id: Long) = "doctor/$id"
    }
    object Booking      : Screen("booking?doctorId={doctorId}") {
        fun createRoute(doctorId: Long? = null) =
            if (doctorId != null) "booking?doctorId=$doctorId" else "booking"
    }
    object Appointments : Screen("appointments")
    object Services     : Screen("services")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,         "Главная",  Icons.Filled.Home,           Icons.Outlined.Home),
    BottomNavItem(Screen.Doctors,      "Врачи",    Icons.Filled.People,         Icons.Outlined.People),
    BottomNavItem(Screen.Appointments, "Записи",   Icons.Filled.Assignment,     Icons.Outlined.Assignment),
    BottomNavItem(Screen.Services,     "Услуги",   Icons.Filled.MedicalServices,Icons.Outlined.MedicalServices),
)

// ══════════════════════════════════════════════
//  Главный Composable
// ══════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DentalApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Скрываем BottomBar на экране записи и профиля врача
    val showBottomBar = currentRoute != null &&
        !currentRoute.startsWith("booking") &&
        !currentRoute.startsWith("doctor/")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    item.label,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = androidx.compose.ui.unit.TextUnit(
                                        10f, androidx.compose.ui.unit.TextUnitType.Sp
                                    )
                                )
                            },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Главная
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToBooking      = { navController.navigate(Screen.Booking.createRoute()) },
                    onNavigateToAppointments = { navController.navigate(Screen.Appointments.route) },
                    onNavigateToDoctors      = { navController.navigate(Screen.Doctors.route) },
                    onNavigateToServices     = { navController.navigate(Screen.Services.route) }
                )
            }

            // Список врачей
            composable(Screen.Doctors.route) {
                DoctorsScreen(
                    onDoctorClick = { id -> navController.navigate(Screen.DoctorProfile.createRoute(id)) }
                )
            }

            // Профиль врача
            composable(
                route = Screen.DoctorProfile.route,
                arguments = listOf(navArgument("doctorId") { type = NavType.LongType })
            ) { backStack ->
                val doctorId = backStack.arguments?.getLong("doctorId") ?: 0L
                DoctorProfileScreen(
                    doctorId = doctorId,
                    onBack = { navController.popBackStack() },
                    onBookAppointment = { id ->
                        navController.navigate(Screen.Booking.createRoute(id))
                    }
                )
            }

            // Запись на приём
            composable(
                route = Screen.Booking.route,
                arguments = listOf(navArgument("doctorId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStack ->
                val doctorId = backStack.arguments?.getLong("doctorId")?.takeIf { it != -1L }
                BookingScreen(
                    preselectedDoctorId = doctorId,
                    onBack = { navController.popBackStack() },
                    onDone = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            // Мои записи
            composable(Screen.Appointments.route) {
                AppointmentsScreen()
            }

            // Услуги
            composable(Screen.Services.route) {
                ServicesScreen(
                    onBookService = { _ ->
                        navController.navigate(Screen.Booking.createRoute())
                    }
                )
            }
        }
    }
}
