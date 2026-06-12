package com.dental.clinic.data.repository

import android.content.Context
import androidx.room.Room
import com.dental.clinic.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class DentalRepository(context: Context) {

    private val db = Room.databaseBuilder(
        context.applicationContext,
        DentalDatabase::class.java,
        "dental_clinic.db"
    ).build()

    private val doctorDao = db.doctorDao()
    private val patientDao = db.patientDao()
    private val appointmentDao = db.appointmentDao()

    init {
        // Заполняем базу начальными данными при первом запуске
        CoroutineScope(Dispatchers.IO).launch {
            seedIfEmpty()
        }
    }

    // ─────────────── Врачи ───────────────
    fun getAllDoctors(): Flow<List<Doctor>> = doctorDao.getAllDoctors()
    suspend fun getDoctorById(id: Long): Doctor? = doctorDao.getDoctorById(id)
    fun getDoctorsBySpecialty(specialty: String) = doctorDao.getDoctorsBySpecialty(specialty)
    suspend fun insertDoctor(doctor: Doctor) = doctorDao.insertDoctor(doctor)
    suspend fun updateDoctor(doctor: Doctor) = doctorDao.updateDoctor(doctor)

    // ─────────────── Пациенты ───────────────
    fun getAllPatients(): Flow<List<Patient>> = patientDao.getAllPatients()
    suspend fun getPatientById(id: Long): Patient? = patientDao.getPatientById(id)
    suspend fun getPatientByPhone(phone: String): Patient? = patientDao.getPatientByPhone(phone)
    suspend fun insertPatient(patient: Patient): Long = patientDao.insertPatient(patient)
    suspend fun updatePatient(patient: Patient) = patientDao.updatePatient(patient)

    // ─────────────── Записи ───────────────
    fun getAllAppointmentsWithDetails(): Flow<List<AppointmentWithDetails>> =
        appointmentDao.getAllAppointmentsWithDetails()

    fun getAppointmentsByPatient(patientId: Long): Flow<List<Appointment>> =
        appointmentDao.getAppointmentsByPatient(patientId)

    fun getAppointmentsByDate(date: String): Flow<List<Appointment>> =
        appointmentDao.getAppointmentsByDate(date)

    suspend fun getAppointmentsByDoctorAndDate(doctorId: Long, date: String): List<Appointment> =
        appointmentDao.getAppointmentsByDoctorAndDate(doctorId, date)

    suspend fun insertAppointment(appointment: Appointment): Long =
        appointmentDao.insertAppointment(appointment)

    suspend fun updateAppointment(appointment: Appointment) =
        appointmentDao.updateAppointment(appointment)

    suspend fun cancelAppointment(id: Long) =
        appointmentDao.updateStatus(id, AppointmentStatus.CANCELLED)

    suspend fun confirmAppointment(id: Long) =
        appointmentDao.updateStatus(id, AppointmentStatus.CONFIRMED)

    suspend fun completeAppointment(id: Long) =
        appointmentDao.updateStatus(id, AppointmentStatus.COMPLETED)

    // ─────────────── Услуги (статические данные) ───────────────
    fun getDentalServices(): List<DentalService> = listOf(
        DentalService(1, "Чистка зубов (профессиональная)", "Ультразвуковая чистка + Air Flow", 4500, 60, ServiceCategory.HYGIENE),
        DentalService(2, "Лечение кариеса", "Световая пломба", 5500, 60, ServiceCategory.THERAPY),
        DentalService(3, "Лечение пульпита", "Депульпирование 1 канала", 8000, 90, ServiceCategory.THERAPY),
        DentalService(4, "Удаление зуба (простое)", "Атравматичное удаление", 4000, 30, ServiceCategory.SURGERY),
        DentalService(5, "Удаление зуба (сложное)", "Ретинированный/дистопированный зуб", 9000, 60, ServiceCategory.SURGERY),
        DentalService(6, "Установка брекетов", "Металлические брекеты (дуга)", 45000, 120, ServiceCategory.ORTHODONTICS),
        DentalService(7, "Виниры", "Керамический винир (1 зуб)", 25000, 120, ServiceCategory.PROSTHETICS),
        DentalService(8, "Коронка металлокерамика", "Установка коронки", 18000, 90, ServiceCategory.PROSTHETICS),
        DentalService(9, "Детский осмотр", "Профилактический осмотр ребёнка", 1500, 30, ServiceCategory.PEDIATRIC),
        DentalService(10, "Отбеливание зубов", "Система ZOOM 4", 25000, 90, ServiceCategory.HYGIENE),
        DentalService(11, "Имплантация", "Установка импланта Nobel Biocare", 85000, 120, ServiceCategory.SURGERY),
        DentalService(12, "Рентген", "Прицельный снимок", 500, 15, ServiceCategory.THERAPY),
    )

    fun getAvailableTimeSlots(doctorId: Long, date: String, bookedTimes: List<String>): List<TimeSlot> {
        val allSlots = listOf(
            "09:00","09:30","10:00","10:30","11:00","11:30",
            "12:00","13:00","13:30","14:00","14:30",
            "15:00","15:30","16:00","16:30","17:00","17:30","18:00"
        )
        return allSlots.map { t -> TimeSlot(t, t !in bookedTimes) }
    }

    // ─────────────── Начальные данные ───────────────
    private suspend fun seedIfEmpty() {
        val existing = doctorDao.getDoctorById(1)
        if (existing != null) return

        doctorDao.insertDoctors(listOf(
            Doctor(1, "Смирнова Елена Владимировна", "Терапевт",  12, 4.9f, "", "101",
                "Специализируется на лечении кариеса, пульпита и профилактике. Работает с безболезненными методами анестезии."),
            Doctor(2, "Иванов Дмитрий Сергеевич",  "Хирург",    8,  4.8f, "", "103",
                "Опытный хирург-стоматолог: удаление зубов любой сложности, имплантация, операции на мягких тканях."),
            Doctor(3, "Козлова Наталья Игоревна",  "Ортодонт",  15, 4.9f, "", "205",
                "Исправление прикуса у детей и взрослых. Работает с брекет-системами, элайнерами и ретейнерами."),
            Doctor(4, "Петров Алексей Николаевич", "Ортопед",   10, 4.7f, "", "204",
                "Протезирование зубов: коронки, виниры, вкладки, съёмные и несъёмные протезы."),
            Doctor(5, "Орлова Мария Александровна","Детский врач",6,  4.9f, "", "102",
                "Лечение молочных и постоянных зубов у детей. Особый подход: без страха и боли."),
            Doctor(6, "Фёдоров Игорь Павлович",   "Пародонтолог",9,  4.8f, "", "106",
                "Лечение заболеваний дёсен, профессиональная гигиена, работа с кровоточивостью и подвижностью зубов.")
        ))
    }
}
