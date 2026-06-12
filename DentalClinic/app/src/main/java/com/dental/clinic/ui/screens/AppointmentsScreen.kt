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
import com.dental.clinic.data.model.*
import com.dental.clinic.ui.components.*
import com.dental.clinic.ui.theme.*
import com.dental.clinic.viewmodel.AppointmentsViewModel

// ══════════════════════════════════════════════
//  Экран "Мои записи"
// ══════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    vm: AppointmentsViewModel = viewModel()
) {
    val upcoming by vm.upcomingAppointments.collectAsState()
    val past     by vm.pastAppointments.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("Мои записи", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = DentalBlue
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Row(
                    Modifier.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Предстоящие")
                    if (upcoming.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Badge { Text(upcoming.size.toString()) }
                    }
                }
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("История", modifier = Modifier.padding(vertical = 12.dp))
            }
        }

        when (selectedTab) {
            0 -> AppointmentsList(
                appointments = upcoming,
                emptyMessage = "Нет предстоящих записей",
                emptyIcon = Icons.Filled.CalendarToday,
                onCancel = { vm.cancelAppointment(it) },
                onConfirm = { vm.confirmAppointment(it) }
            )
            1 -> AppointmentsList(
                appointments = past,
                emptyMessage = "История записей пуста",
                emptyIcon = Icons.Filled.History
            )
        }
    }
}

@Composable
private fun AppointmentsList(
    appointments: List<com.dental.clinic.data.repository.AppointmentWithDetails>,
    emptyMessage: String,
    emptyIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onCancel: ((Long) -> Unit)? = null,
    onConfirm: ((Long) -> Unit)? = null
) {
    if (appointments.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(emptyIcon, null, tint = DentalGray.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(12.dp))
                Text(emptyMessage, style = MaterialTheme.typography.bodyLarge, color = DentalGray)
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(appointments, key = { it.id }) { appt ->
                AppointmentCard(
                    appointment = appt,
                    onCancel = onCancel?.let { cb -> { cb(appt.id) } },
                    onConfirm = onConfirm?.let { cb -> { cb(appt.id) } }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ══════════════════════════════════════════════
//  Экран "Услуги"
// ══════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    onBookService: (DentalService) -> Unit = {}
) {
    // Статические данные, репозиторий не нужен
    val services = remember {
        listOf(
            DentalService(1,  "Чистка зубов (профессиональная)", "Ультразвуковая чистка + Air Flow", 4500, 60, ServiceCategory.HYGIENE),
            DentalService(2,  "Лечение кариеса",  "Световая пломба", 5500, 60, ServiceCategory.THERAPY),
            DentalService(3,  "Лечение пульпита", "Депульпирование 1 канала", 8000, 90, ServiceCategory.THERAPY),
            DentalService(4,  "Удаление зуба (простое)", "Атравматичное удаление", 4000, 30, ServiceCategory.SURGERY),
            DentalService(5,  "Удаление зуба (сложное)", "Ретинированный зуб", 9000, 60, ServiceCategory.SURGERY),
            DentalService(6,  "Установка брекетов", "Металлические брекеты (дуга)", 45000, 120, ServiceCategory.ORTHODONTICS),
            DentalService(7,  "Виниры", "Керамический винир (1 зуб)", 25000, 120, ServiceCategory.PROSTHETICS),
            DentalService(8,  "Коронка металлокерамика", "Установка коронки", 18000, 90, ServiceCategory.PROSTHETICS),
            DentalService(9,  "Детский осмотр", "Профилактический осмотр", 1500, 30, ServiceCategory.PEDIATRIC),
            DentalService(10, "Отбеливание (ZOOM 4)", "Профессиональное отбеливание", 25000, 90, ServiceCategory.HYGIENE),
            DentalService(11, "Имплантация", "Nobel Biocare имплант", 85000, 120, ServiceCategory.SURGERY),
            DentalService(12, "Рентген", "Прицельный снимок", 500, 15, ServiceCategory.THERAPY),
        )
    }

    val grouped = services.groupBy { it.category }
    var selectedCategory by remember { mutableStateOf<ServiceCategory?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("Услуги клиники", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        // Фильтр категорий
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Все") }
                )
            }
            items(ServiceCategory.values()) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DentalBlueLight,
                        selectedLabelColor = DentalBlue
                    )
                )
            }
        }

        val filtered = if (selectedCategory == null) grouped
        else mapOf(selectedCategory!! to (grouped[selectedCategory!!] ?: emptyList()))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filtered.forEach { (cat, items) ->
                item {
                    CategoryHeader(cat)
                }
                items(items) { svc ->
                    ServiceDetailCard(svc, onBookService)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun CategoryHeader(category: ServiceCategory) {
    val (color, icon) = when (category) {
        ServiceCategory.THERAPY      -> DentalBlue  to Icons.Filled.MedicalServices
        ServiceCategory.SURGERY      -> DentalRed   to Icons.Filled.ContentCut
        ServiceCategory.ORTHODONTICS -> Color(0xFF7B1FA2) to Icons.Filled.AutoFixHigh
        ServiceCategory.PROSTHETICS  -> DentalOrange to Icons.Filled.Architecture
        ServiceCategory.PEDIATRIC    -> Color(0xFFD81B60) to Icons.Filled.ChildCare
        ServiceCategory.HYGIENE      -> DentalMint  to Icons.Filled.CleaningServices
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            category.label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ServiceDetailCard(
    service: DentalService,
    onBook: (DentalService) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(service.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(service.description, style = MaterialTheme.typography.bodySmall, color = DentalGray)
                }
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${service.price} ₽",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DentalBlue
                    )
                    Text(
                        "${service.durationMinutes} мин",
                        style = MaterialTheme.typography.bodySmall,
                        color = DentalGray
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onBook(service) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DentalBlue),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DentalBlue)
            ) {
                Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Записаться", fontSize = 13.sp)
            }
        }
    }
}
