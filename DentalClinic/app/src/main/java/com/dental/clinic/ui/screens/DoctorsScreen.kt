package com.dental.clinic.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dental.clinic.data.model.Doctor
import com.dental.clinic.ui.components.*
import com.dental.clinic.ui.theme.*
import com.dental.clinic.viewmodel.DoctorsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsScreen(
    onDoctorClick: (Long) -> Unit,
    vm: DoctorsViewModel = viewModel()
) {
    val doctors      by vm.filteredDoctors.collectAsState()
    val specialties  by vm.specialties.collectAsState()
    val selected     by vm.selectedSpecialty.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Топбар
        TopAppBar(
            title = { Text("Наши врачи", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Фильтр специализаций
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selected == null,
                    onClick = { vm.filterBySpecialty(null) },
                    label = { Text("Все") }
                )
            }
            items(specialties) { spec ->
                FilterChip(
                    selected = selected == spec,
                    onClick = { vm.filterBySpecialty(spec) },
                    label = { Text(spec) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DentalBlueLight,
                        selectedLabelColor = DentalBlue
                    )
                )
            }
        }

        // Список врачей
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(doctors, key = { it.id }) { doctor ->
                DoctorCard(doctor = doctor, onClick = { onDoctorClick(doctor.id) })
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ── Страница профиля врача ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(
    doctorId: Long,
    onBack: () -> Unit,
    onBookAppointment: (Long) -> Unit,
    vm: DoctorsViewModel = viewModel()
) {
    var doctor by remember { mutableStateOf<Doctor?>(null) }

    LaunchedEffect(doctorId) {
        doctor = vm.getDoctorById(doctorId)
    }

    val d = doctor ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Шапка
        TopAppBar(
            title = {},
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Назад")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Профиль-хедер
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DentalBlue)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(56.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(d.name, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    SpecialtyBadge(specialty = d.specialty)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        DoctorStatItem("⭐ ${d.rating}", "Рейтинг")
                        DoctorStatItem("${d.experience} лет", "Опыт")
                        DoctorStatItem("каб. ${d.cabinet}", "Кабинет")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // О враче
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("О специалисте", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(d.description.ifBlank { "Опытный специалист клиники DentalCare." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        // Кнопка записи
        Surface(shadowElevation = 8.dp) {
            Button(
                onClick = { onBookAppointment(d.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DentalBlue)
            ) {
                Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Записаться к этому врачу", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun DoctorStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
    }
}
