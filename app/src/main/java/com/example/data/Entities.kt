package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val serviceName: String,
    val dateStr: String,
    val timeStr: String,
    val status: String, // "Confirmado", "Pendente", "Cancelado"
    val professional: String = "Prof. Cláudio"
)

@Entity(tableName = "automation_templates")
data class AutomationTemplate(
    @PrimaryKey val id: String, // "created", "rem_24h", "rem_1h", "follow_up"
    val name: String,
    val triggerType: String,
    val messageText: String,
    val isEnabled: Boolean
)
