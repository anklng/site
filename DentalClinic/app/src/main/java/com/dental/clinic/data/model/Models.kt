package com.dental.clinic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

// ─────────────────── Врач ───────────────────
@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val specialty: String,       // Терапевт, Хирург, Ортодонт и т.д.
    val experience: Int,         // лет опыта
    val rating: Float,
    val photoRes: String = "",   // имя ресурса или URL
    val cabinet: String,         // номер кабинета
    val description: String = ""
)

// ─────────────────── Пациент ───────────────────
@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val birthDate: String,        // ISO формат: "1990-05-20"
    val email: String = "",
    val medicalHistory: String = ""
)

// ─────────────────── Запись на приём ───────────────────
@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val doctorId: Long,
    val date: String,             // ISO: "2024-03-15"
    val time: String,             // "09:00"
    val serviceType: String,      // вид услуги
    val status: AppointmentStatus = AppointmentStatus.SCHEDULED,
    val notes: String = "",
    val duration: Int = 60        // в минутах
)

enum class AppointmentStatus(val label: String, val color: Long) {
    SCHEDULED("Запланировано", 0xFF4A90E2),
    CONFIRMED("Подтверждено",  0xFF27AE60),
    COMPLETED("Завершено",     0xFF95A5A6),
    CANCELLED("Отменено",      0xFFE74C3C)
}

// ─────────────────── Услуги клиники ───────────────────
data class DentalService(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int,               // руб.
    val durationMinutes: Int,
    val category: ServiceCategory
)

enum class ServiceCategory(val label: String) {
    THERAPY("Терапия"),
    SURGERY("Хирургия"),
    ORTHODONTICS("Ортодонтия"),
    PROSTHETICS("Протезирование"),
    PEDIATRIC("Детская стоматология"),
    HYGIENE("Гигиена")
}

// ─────────────────── Временной слот ───────────────────
data class TimeSlot(
    val time: String,
    val isAvailable: Boolean
)
