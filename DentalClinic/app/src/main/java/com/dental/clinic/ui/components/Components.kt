package com.dental.clinic.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.dental.clinic.data.model.*
import com.dental.clinic.data.repository.AppointmentWithDetails
import com.dental.clinic.ui.theme.*

// ─────────────── Карточка врача ───────────────
@Composable
fun DoctorCard(
    doctor: Doctor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Аватар врача
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(DentalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = DentalBlue,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doctor.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                SpecialtyBadge(specialty = doctor.specialty)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = DentalOrange, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${doctor.rating}", style = MaterialTheme.typography.bodySmall, color = DentalOrange)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Filled.MedicalServices, null, tint = DentalGray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Опыт ${doctor.experience} лет", style = MaterialTheme.typography.bodySmall, color = DentalGray)
                }
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = DentalGray
            )
        }
    }
}

// ─────────────── Бейдж специализации ───────────────
@Composable
fun SpecialtyBadge(specialty: String) {
    val (bg, fg) = when (specialty) {
        "Хирург"        -> DentalRed.copy(alpha = 0.12f)  to DentalRed
        "Ортодонт"      -> Color(0xFFE8D5FB)              to Color(0xFF7B1FA2)
        "Ортопед"       -> Color(0xFFFFF3CD)              to Color(0xFFF57F17)
        "Пародонтолог"  -> DentalMintLight                to DentalMint
        "Детский врач"  -> Color(0xFFFFE0F0)              to Color(0xFFD81B60)
        else            -> DentalBlueLight                to DentalBlue
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(specialty, style = MaterialTheme.typography.labelLarge, color = fg, fontSize = 11.sp)
    }
}

// ─────────────── Карточка записи ───────────────
@Composable
fun AppointmentCard(
    appointment: AppointmentWithDetails,
    onCancel: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val statusColor = Color(appointment.status.color)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Заголовок: статус + дата
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(status = appointment.status)
                Text(
                    text = formatDate(appointment.date),
                    style = MaterialTheme.typography.titleSmall,
                    color = DentalBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            // Врач
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, null, tint = DentalBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(appointment.doctorName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(appointment.doctorSpecialty, style = MaterialTheme.typography.bodySmall, color = DentalGray)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Время
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, null, tint = DentalMint, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("${appointment.time}  •  ${appointment.duration} мин", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(8.dp))

            // Услуга
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocalHospital, null, tint = DentalOrange, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(appointment.serviceType, style = MaterialTheme.typography.bodyMedium)
            }

            // Пациент
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccountCircle, null, tint = DentalGray, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(appointment.patientName, style = MaterialTheme.typography.bodyMedium, color = DentalGray)
            }

            // Заметки
            if (appointment.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Notes, null, tint = DentalGray, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(appointment.notes, style = MaterialTheme.typography.bodySmall, color = DentalGray)
                }
            }

            // Кнопки действий
            if (appointment.status == AppointmentStatus.SCHEDULED ||
                appointment.status == AppointmentStatus.CONFIRMED) {
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onConfirm != null && appointment.status == AppointmentStatus.SCHEDULED) {
                        OutlinedButton(
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DentalMint),
                            border = BorderStroke(1.dp, DentalMint)
                        ) {
                            Text("Подтвердить", fontSize = 12.sp)
                        }
                    }
                    if (onCancel != null) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DentalRed),
                            border = BorderStroke(1.dp, DentalRed)
                        ) {
                            Text("Отменить", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────── Чип статуса ───────────────
@Composable
fun StatusChip(status: AppointmentStatus) {
    val color = Color(status.color)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(status.label, style = MaterialTheme.typography.labelLarge, color = color, fontSize = 11.sp)
    }
}

// ─────────────── Карточка услуги ───────────────
@Composable
fun ServiceCard(
    service: DentalService,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val border = if (isSelected) BorderStroke(2.dp, DentalBlue) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    val bg = if (isSelected) DentalBlueLight else MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = border,
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(service.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(service.description, style = MaterialTheme.typography.bodySmall, color = DentalGray)
                Spacer(Modifier.height(6.dp))
                Row {
                    InfoTag(Icons.Filled.Timer, "${service.durationMinutes} мин")
                    Spacer(Modifier.width(8.dp))
                    InfoTag(Icons.Filled.AttachMoney, "${service.price} ₽")
                }
            }
            if (isSelected) {
                Icon(Icons.Filled.CheckCircle, null, tint = DentalBlue, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun InfoTag(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = DentalGray, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(3.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = DentalGray)
    }
}

// ─────────────── Слот времени ───────────────
@Composable
fun TimeSlotButton(
    slot: TimeSlot,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        isSelected        -> DentalBlue
        slot.isAvailable  -> MaterialTheme.colorScheme.surface
        else              -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    }
    val textColor = when {
        isSelected       -> Color.White
        slot.isAvailable -> MaterialTheme.colorScheme.onSurface
        else             -> DentalGray
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = if (slot.isAvailable) MaterialTheme.colorScheme.outline else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = slot.isAvailable, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(slot.time, style = MaterialTheme.typography.bodyMedium, color = textColor, fontWeight = FontWeight.Medium)
    }
}

// ─────────────── Прогресс шагов ───────────────
@Composable
fun BookingStepIndicator(currentStep: Int, totalSteps: Int = 4) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { i ->
            val active   = i < currentStep
            val isCurrent= i == currentStep - 1
            Box(
                modifier = Modifier
                    .size(if (isCurrent) 12.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (active || isCurrent) DentalBlue else DentalGray.copy(alpha = 0.3f))
            )
            if (i < totalSteps - 1) {
                Spacer(
                    Modifier
                        .width(20.dp)
                        .height(2.dp)
                        .background(if (active) DentalBlue else DentalGray.copy(alpha = 0.3f))
                )
            }
        }
    }
}

// ─────────────── Вспомогательные функции ───────────────
fun formatDate(isoDate: String): String {
    return try {
        val months = listOf("","янв","фев","мар","апр","май","июн","июл","авг","сен","окт","ноя","дек")
        val days   = listOf("вс","пн","вт","ср","чт","пт","сб")
        val parts = isoDate.split("-")
        val y = parts[0].toInt(); val m = parts[1].toInt(); val d = parts[2].toInt()
        val cal = java.util.Calendar.getInstance().also { it.set(y, m-1, d) }
        val dow = days[cal.get(java.util.Calendar.DAY_OF_WEEK) - 1]
        "$d ${months[m]}, $dow"
    } catch (e: Exception) { isoDate }
}
