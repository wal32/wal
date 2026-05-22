package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY id DESC")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: Appointment)

    @Update
    suspend fun update(appointment: Appointment)

    @Delete
    suspend fun delete(appointment: Appointment)

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface AutomationTemplateDao {
    @Query("SELECT * FROM automation_templates")
    fun getAllTemplates(): Flow<List<AutomationTemplate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: AutomationTemplate)

    @Update
    suspend fun update(template: AutomationTemplate)

    @Query("SELECT * FROM automation_templates WHERE id = :id")
    suspend fun getTemplateById(id: String): AutomationTemplate?
}
