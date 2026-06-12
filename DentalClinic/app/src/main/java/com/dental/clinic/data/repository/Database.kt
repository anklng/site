package com.dental.clinic.data.repository

import androidx.room.*
import com.dental.clinic.data.model.Appointment
import com.dental.clinic.data.model.AppointmentStatus
import com.dental.clinic.data.model.Doctor
import com.dental.clinic.data.model.Patient
import kotlinx.coroutines.flow.Flow

// ═══════════════════════════════════════════
//  DAOs
// ═══════════════════════════════════════════

@Dao
interface DoctorDao {
    @Query("SELECT * FROM doctors ORDER BY name ASC")
    fun getAllDoctors(): Flow<List<Doctor>>

    @Query("SELECT * FROM doctors WHERE id = :id")
    suspend fun getDoctorById(id: Long): Doctor?

    @Query("SELECT * FROM doctors WHERE specialty = :specialty")
    fun getDoctorsBySpecialty(specialty: String): Flow<List<Doctor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctor(doctor: Doctor): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctors(doctors: List<Doctor>)

    @Update
    suspend fun updateDoctor(doctor: Doctor)

    @Delete
    suspend fun deleteDoctor(doctor: Doctor)
}

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY fullName ASC")
    fun getAllPatients(): Flow<List<Patient>>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getPatientById(id: Long): Patient?

    @Query("SELECT * FROM patients WHERE phone = :phone LIMIT 1")
    suspend fun getPatientByPhone(phone: String): Patient?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: Patient): Long

    @Update
    suspend fun updatePatient(patient: Patient)

    @Delete
    suspend fun deletePatient(patient: Patient)
}

@Dao
interface AppointmentDao {
    @Query("""
        SELECT a.*, d.name as doctorName, d.specialty as doctorSpecialty, p.fullName as patientName
        FROM appointments a
        JOIN doctors d ON a.doctorId = d.id
        JOIN patients p ON a.patientId = p.id
        ORDER BY a.date ASC, a.time ASC
    """)
    fun getAllAppointmentsWithDetails(): Flow<List<AppointmentWithDetails>>

    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY date DESC, time DESC")
    fun getAppointmentsByPatient(patientId: Long): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE doctorId = :doctorId AND date = :date ORDER BY time ASC")
    suspend fun getAppointmentsByDoctorAndDate(doctorId: Long, date: String): List<Appointment>

    @Query("SELECT * FROM appointments WHERE date = :date ORDER BY time ASC")
    fun getAppointmentsByDate(date: String): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getAppointmentById(id: Long): Appointment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment): Long

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)

    @Query("UPDATE appointments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: AppointmentStatus)
}

// Данные для отображения (JOIN результат)
data class AppointmentWithDetails(
    val id: Long,
    val patientId: Long,
    val doctorId: Long,
    val date: String,
    val time: String,
    val serviceType: String,
    val status: AppointmentStatus,
    val notes: String,
    val duration: Int,
    val doctorName: String,
    val doctorSpecialty: String,
    val patientName: String
)

// ═══════════════════════════════════════════
//  База данных
// ═══════════════════════════════════════════

@Database(
    entities = [Doctor::class, Patient::class, Appointment::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DentalDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao
    abstract fun patientDao(): PatientDao
    abstract fun appointmentDao(): AppointmentDao
}

class Converters {
    @TypeConverter
    fun fromStatus(status: AppointmentStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): AppointmentStatus =
        AppointmentStatus.valueOf(value)
}
