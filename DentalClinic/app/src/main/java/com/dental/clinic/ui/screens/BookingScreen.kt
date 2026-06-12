package com.dental.clinic.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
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
import com.dental.clinic.viewmodel.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    preselectedDoctorId: Long? = null,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: BookingViewModel = viewModel()
) {
    val step           by vm.bookingStep.collectAsState()
    val selectedDoctor by vm.selectedDoctor.collectAsState()
    val selectedService by vm.selectedService.collectAsState()
    val bookingResult  by vm.bookingResult.collectAsState()

    // Если пришли с профиля врача — предвыбрать врача
    LaunchedEffect(preselectedDoctorId) {
        if (preselectedDoctorId != null) {
            val doc = vm.doctors.value.find { it.id == preselectedDoctorId }
            doc?.let { vm.selectDoctor(it) }
        }
    }

    val stepIndex = when (step) {
        BookingStep.SELECT_DOCTOR   -> 1
        BookingStep.SELECT_SERVICE  -> 2
        BookingStep.SELECT_DATE_TIME-> 3
        BookingStep.PATIENT_INFO    -> 4
        BookingStep.CONFIRMATION    -> 4
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (step) {
                            BookingStep.SELECT_DOCTOR    -> "Выбор врача"
                            BookingStep.SELECT_SERVICE   -> "Выбор услуги"
                            BookingStep.SELECT_DATE_TIME -> "Дата и время"
                            BookingStep.PATIENT_INFO     -> "Данные пациента"
                            BookingStep.CONFIRMATION     -> "Запись создана"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (step != BookingStep.CONFIRMATION) {
                        IconButton(onClick = {
                            if (step == BookingStep.SELECT_DOCTOR) onBack()
                            else vm.goBack()
                        }) {
                            Icon(Icons.Filled.ArrowBack, "Назад")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Индикатор шагов
            if (step != BookingStep.CONFIRMATION) {
                BookingStepIndicator(currentStep = stepIndex)
            }

            when (step) {
                BookingStep.SELECT_DOCTOR    -> StepSelectDoctor(vm)
                BookingStep.SELECT_SERVICE   -> StepSelectService(vm, selectedDoctor)
                BookingStep.SELECT_DATE_TIME -> StepSelectDateTime(vm, selectedDoctor, selectedService)
                BookingStep.PATIENT_INFO     -> StepPatientInfo(vm)
                BookingStep.CONFIRMATION     -> StepConfirmation(bookingResult, onDone, vm)
            }
        }
    }
}

// ─── Шаг 1: Выбор врача ───
@Composable
private fun StepSelectDoctor(vm: BookingViewModel) {
    val doctors    by vm.doctors.collectAsState()
    var search by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Поиск по имени или специальности") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        val filtered = doctors.filter {
            search.isBlank() ||
            it.name.contains(search, ignoreCase = true) ||
            it.specialty.contains(search, ignoreCase = true)
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { doc ->
                DoctorCard(doctor = doc, onClick = { vm.selectDoctor(doc) })
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ─── Шаг 2: Выбор услуги ───
@Composable
private fun StepSelectService(vm: BookingViewModel, selectedDoctor: Doctor?) {
    val selectedService by vm.selectedService.collectAsState()
    val services = vm.services

    Column(modifier = Modifier.fillMaxSize()) {
        // Выбранный врач
        selectedDoctor?.let { doc ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = DentalBlueLight),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Person, null, tint = DentalBlue)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(doc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(doc.specialty, style = MaterialTheme.typography.bodySmall, color = DentalBlue)
                    }
                }
            }
        }

        // Группировка по категории
        val grouped = services.groupBy { it.category }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            grouped.forEach { (cat, items) ->
                item {
                    Text(
                        cat.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = DentalGray,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                }
                items(items) { svc ->
                    ServiceCard(
                        service = svc,
                        isSelected = selectedService?.id == svc.id,
                        onClick = { vm.selectService(svc) }
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ─── Шаг 3: Дата и время ───
@Composable
private fun StepSelectDateTime(
    vm: BookingViewModel,
    selectedDoctor: Doctor?,
    selectedService: DentalService?
) {
    val selectedDate by vm.selectedDate.collectAsState()
    val selectedTime by vm.selectedTime.collectAsState()
    val slots        by vm.timeSlots.collectAsState()

    // Генерируем следующие 30 дней
    val today = LocalDate.now()
    val dates = (0..29).map { today.plusDays(it.toLong()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Краткое резюме
        SummaryCard(selectedDoctor, selectedService)

        // Выбор даты
        Text(
            "Выберите дату",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(dates) { date ->
                val iso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val isSelected = selectedDate == iso
                val isWeekend = date.dayOfWeek.value >= 6

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) DentalBlue else MaterialTheme.colorScheme.surface)
                        .border(
                            1.dp,
                            if (isSelected) DentalBlue else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { vm.selectDate(iso) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        date.dayOfWeek.name.take(2).lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) Color.White else if (isWeekend) DentalRed else DentalGray
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        date.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else DentalGray
                    )
                }
            }
        }

        // Выбор времени
        if (selectedDate != null) {
            Text(
                "Доступное время",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp)
            )

            if (slots.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DentalBlue)
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slots.chunked(4).forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            row.forEach { slot ->
                                Box(modifier = Modifier.weight(1f)) {
                                    TimeSlotButton(
                                        slot = slot,
                                        isSelected = selectedTime == slot.time,
                                        onClick = { vm.selectTime(slot.time) }
                                    )
                                }
                            }
                            // Заполнение пустых ячеек
                            repeat(4 - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Легенда
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(DentalBlue, "Выбрано")
            LegendItem(MaterialTheme.colorScheme.surface, "Свободно")
            LegendItem(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), "Занято")
        }

        // Кнопка Далее
        val canProceed = selectedDate != null && selectedTime != null
        Button(
            onClick = { vm.goToPatientInfo() },
            enabled = canProceed,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DentalBlue)
        ) {
            Text("Далее — данные пациента", fontSize = 15.sp)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(0.5.dp, DentalGray.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = DentalGray)
    }
}

// ─── Шаг 4: Данные пациента ───
@Composable
private fun StepPatientInfo(vm: BookingViewModel) {
    val name  by vm.patientName.collectAsState()
    val phone by vm.patientPhone.collectAsState()
    val birth by vm.patientBirth.collectAsState()
    val email by vm.patientEmail.collectAsState()
    val notes by vm.notes.collectAsState()
    val result by vm.bookingResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Text(
            "Ваши контактные данные",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text("* — обязательные поля", style = MaterialTheme.typography.bodySmall, color = DentalGray)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { vm.patientName.value = it },
            label = { Text("ФИО пациента *") },
            leadingIcon = { Icon(Icons.Filled.Person, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { vm.patientPhone.value = it },
            label = { Text("Телефон *") },
            leadingIcon = { Icon(Icons.Filled.Phone, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            placeholder = { Text("+7 (___) ___-__-__") }
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = birth,
            onValueChange = { vm.patientBirth.value = it },
            label = { Text("Дата рождения * (ГГГГ-ММ-ДД)") },
            leadingIcon = { Icon(Icons.Filled.Cake, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            placeholder = { Text("1990-01-15") }
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { vm.patientEmail.value = it },
            label = { Text("E-mail (необязательно)") },
            leadingIcon = { Icon(Icons.Filled.Email, null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { vm.notes.value = it },
            label = { Text("Примечания к записи") },
            leadingIcon = { Icon(Icons.Filled.Notes, null) },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            shape = RoundedCornerShape(12.dp),
            maxLines = 4,
            placeholder = { Text("Аллергии, жалобы, особые пожелания...") }
        )

        // Ошибка
        if (result is BookingResult.Error) {
            Spacer(Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = DentalRed.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Error, null, tint = DentalRed)
                    Spacer(Modifier.width(8.dp))
                    Text((result as BookingResult.Error).message, color = DentalRed)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { vm.confirmBooking() },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DentalBlue)
        ) {
            Icon(Icons.Filled.CheckCircle, null)
            Spacer(Modifier.width(8.dp))
            Text("Подтвердить запись", fontSize = 16.sp)
        }

        Spacer(Modifier.height(32.dp))
    }
}

// ─── Шаг 5: Подтверждение ───
@Composable
private fun StepConfirmation(
    result: BookingResult?,
    onDone: () -> Unit,
    vm: BookingViewModel
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(DentalMint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = DentalMint, modifier = Modifier.size(60.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Запись успешно создана!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            if (result is BookingResult.Success) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DentalMintLight),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        result.message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DentalDark
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    vm.resetBooking()
                    onDone()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DentalBlue)
            ) {
                Text("На главную", fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = { vm.resetBooking() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Создать ещё одну запись", fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun SummaryCard(doctor: Doctor?, service: DentalService?) {
    if (doctor == null && service == null) return
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = DentalBlueLight),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            doctor?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Person, null, tint = DentalBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${it.name} (${it.specialty})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            service?.let {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MedicalServices, null, tint = DentalBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${it.name}  •  ${it.price} ₽", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
