package com.dental.clinic.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dental.clinic.data.model.*
import com.dental.clinic.data.repository.AppointmentWithDetails
import com.dental.clinic.data.repository.DentalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ═══════════════════════════════════════════════════
//  ViewModel — Главная и список врачей
// ═══════════════════════════════════════════════════

class DoctorsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DentalRepository(application)

    val doctors: StateFlow<List<Doctor>> = repo.getAllDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSpecialty = MutableStateFlow<String?>(null)
    val selectedSpecialty: StateFlow<String?> = _selectedSpecialty

    val filteredDoctors: StateFlow<List<Doctor>> = combine(doctors, _selectedSpecialty) { list, spec ->
        if (spec == null) list else list.filter { it.specialty == spec }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun filterBySpecialty(specialty: String?) { _selectedSpecialty.value = specialty }

    val specialties: StateFlow<List<String>> = doctors
        .map { it.map { d -> d.specialty }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getDoctorById(id: Long): Doctor? = repo.getDoctorById(id)
}

// ═══════════════════════════════════════════════════
//  ViewModel — Запись на приём
// ═══════════════════════════════════════════════════

class BookingViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DentalRepository(application)

    // Шаг бронирования
    private val _bookingStep = MutableStateFlow(BookingStep.SELECT_DOCTOR)
    val bookingStep: StateFlow<BookingStep> = _bookingStep

    // Выбранные данные
    private val _selectedDoctor = MutableStateFlow<Doctor?>(null)
    val selectedDoctor: StateFlow<Doctor?> = _selectedDoctor

    private val _selectedService = MutableStateFlow<DentalService?>(null)
    val selectedService: StateFlow<DentalService?> = _selectedService

    private val _selectedDate = MutableStateFlow<String?>(null)
    val selectedDate: StateFlow<String?> = _selectedDate

    private val _selectedTime = MutableStateFlow<String?>(null)
    val selectedTime: StateFlow<String?> = _selectedTime

    // Список всех врачей и услуг
    val doctors: StateFlow<List<Doctor>> = repo.getAllDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val services: List<DentalService> = repo.getDentalServices()

    // Слоты для выбранного врача и даты
    private val _timeSlots = MutableStateFlow<List<TimeSlot>>(emptyList())
    val timeSlots: StateFlow<List<TimeSlot>> = _timeSlots

    // Сообщение об успехе/ошибке
    private val _bookingResult = MutableStateFlow<BookingResult?>(null)
    val bookingResult: StateFlow<BookingResult?> = _bookingResult

    // Форма пациента
    val patientName  = MutableStateFlow("")
    val patientPhone = MutableStateFlow("")
    val patientBirth = MutableStateFlow("")
    val patientEmail = MutableStateFlow("")
    val notes        = MutableStateFlow("")

    fun selectDoctor(doctor: Doctor) {
        _selectedDoctor.value = doctor
        _bookingStep.value = BookingStep.SELECT_SERVICE
    }

    fun selectService(service: DentalService) {
        _selectedService.value = service
        _bookingStep.value = BookingStep.SELECT_DATE_TIME
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        _selectedTime.value = null
        loadTimeSlots(date)
    }

    fun selectTime(time: String) { _selectedTime.value = time }

    fun goToPatientInfo() { _bookingStep.value = BookingStep.PATIENT_INFO }
    fun goBack() {
        _bookingStep.value = when (_bookingStep.value) {
            BookingStep.SELECT_SERVICE    -> BookingStep.SELECT_DOCTOR
            BookingStep.SELECT_DATE_TIME  -> BookingStep.SELECT_SERVICE
            BookingStep.PATIENT_INFO      -> BookingStep.SELECT_DATE_TIME
            else -> BookingStep.SELECT_DOCTOR
        }
    }

    private fun loadTimeSlots(date: String) {
        val doctor = _selectedDoctor.value ?: return
        viewModelScope.launch {
            val booked = repo.getAppointmentsByDoctorAndDate(doctor.id, date)
                .filter { it.status != AppointmentStatus.CANCELLED }
                .map { it.time }
            _timeSlots.value = repo.getAvailableTimeSlots(doctor.id, date, booked)
        }
    }

    fun confirmBooking() {
        viewModelScope.launch {
            val doctor  = _selectedDoctor.value  ?: return@launch
            val service = _selectedService.value ?: return@launch
            val date    = _selectedDate.value    ?: return@launch
            val time    = _selectedTime.value    ?: return@launch
            val phone   = patientPhone.value.trim()

            if (patientName.value.isBlank() || phone.isBlank() || patientBirth.value.isBlank()) {
                _bookingResult.value = BookingResult.Error("Заполните обязательные поля")
                return@launch
            }

            // Найти или создать пациента
            val existingPatient = repo.getPatientByPhone(phone)
            val patientId = existingPatient?.id ?: repo.insertPatient(
                Patient(
                    fullName = patientName.value.trim(),
                    phone = phone,
                    birthDate = patientBirth.value.trim(),
                    email = patientEmail.value.trim()
                )
            )

            repo.insertAppointment(
                Appointment(
                    patientId = patientId,
                    doctorId  = doctor.id,
                    date      = date,
                    time      = time,
                    serviceType = service.name,
                    duration  = service.durationMinutes,
                    notes     = notes.value.trim(),
                    status    = AppointmentStatus.SCHEDULED
                )
            )

            _bookingResult.value = BookingResult.Success(
                "Запись создана!\n${doctor.name}\n$date в $time"
            )
            _bookingStep.value = BookingStep.CONFIRMATION
        }
    }

    fun resetBooking() {
        _selectedDoctor.value  = null
        _selectedService.value = null
        _selectedDate.value    = null
        _selectedTime.value    = null
        _bookingResult.value   = null
        patientName.value  = ""
        patientPhone.value = ""
        patientBirth.value = ""
        patientEmail.value = ""
        notes.value        = ""
        _bookingStep.value = BookingStep.SELECT_DOCTOR
    }
}

enum class BookingStep { SELECT_DOCTOR, SELECT_SERVICE, SELECT_DATE_TIME, PATIENT_INFO, CONFIRMATION }
sealed class BookingResult {
    data class Success(val message: String) : BookingResult()
    data class Error(val message: String)   : BookingResult()
}

// ═══════════════════════════════════════════════════
//  ViewModel — Мои записи
// ═══════════════════════════════════════════════════

class AppointmentsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DentalRepository(application)

    val allAppointments: StateFlow<List<AppointmentWithDetails>> =
        repo.getAllAppointmentsWithDetails()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingAppointments: StateFlow<List<AppointmentWithDetails>> = allAppointments.map { list ->
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        list.filter {
            it.date >= today &&
            it.status != AppointmentStatus.CANCELLED &&
            it.status != AppointmentStatus.COMPLETED
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pastAppointments: StateFlow<List<AppointmentWithDetails>> = allAppointments.map { list ->
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        list.filter { it.date < today || it.status == AppointmentStatus.COMPLETED || it.status == AppointmentStatus.CANCELLED }
            .sortedByDescending { it.date }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cancelAppointment(id: Long) {
        viewModelScope.launch { repo.cancelAppointment(id) }
    }
    fun confirmAppointment(id: Long) {
        viewModelScope.launch { repo.confirmAppointment(id) }
    }
}
