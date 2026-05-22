package com.example.data

import kotlinx.coroutines.flow.Flow

class AgendaRepository(
    private val appointmentDao: AppointmentDao,
    private val automationTemplateDao: AutomationTemplateDao
) {
    val allAppointments: Flow<List<Appointment>> = appointmentDao.getAllAppointments()
    val allTemplates: Flow<List<AutomationTemplate>> = automationTemplateDao.getAllTemplates()

    suspend fun insertAppointment(appointment: Appointment) {
        appointmentDao.insert(appointment)
    }

    suspend fun updateAppointment(appointment: Appointment) {
        appointmentDao.update(appointment)
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.delete(appointment)
    }

    suspend fun deleteAppointmentById(id: Int) {
        appointmentDao.deleteById(id)
    }

    suspend fun insertTemplate(template: AutomationTemplate) {
        automationTemplateDao.insert(template)
    }

    suspend fun updateTemplate(template: AutomationTemplate) {
        automationTemplateDao.update(template)
    }
}
