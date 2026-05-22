package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Appointment::class, AutomationTemplate::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao
    abstract fun automationTemplateDao(): AutomationTemplateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agendazap_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDb(database)
                }
            }
        }

        suspend fun populateDb(db: AppDatabase) {
            val appointmentDao = db.appointmentDao()
            val templateDao = db.automationTemplateDao()

            // Predecorate templates
            templateDao.insert(AutomationTemplate(
                id = "created",
                name = "Agendamento Criado",
                triggerType = "No momento do agendamento",
                messageText = "Olá {{nome_cliente}}! Seu agendamento para {{data}} às {{hora}} na Unidade {{unidade}} foi confirmado. Te esperamos!",
                isEnabled = true
            ))
            templateDao.insert(AutomationTemplate(
                id = "rem_24h",
                name = "Lembrete 24h Antes",
                triggerType = "24 horas antes do horário",
                messageText = "Oi {{nome_cliente}}! Passando para lembrar do seu horário amanhã às {{hora}}. Podemos confirmar sua presença?",
                isEnabled = true
            ))
            templateDao.insert(AutomationTemplate(
                id = "rem_1h",
                name = "Lembrete 1h Antes",
                triggerType = "1 hora antes do horário",
                messageText = "Falta pouco! Seu agendamento é em 1 hora. Já estamos preparando tudo por aqui para te receber.",
                isEnabled = true
            ))
            templateDao.insert(AutomationTemplate(
                id = "follow_up",
                name = "Follow-up Pós-Visita",
                triggerType = "6 horas após o atendimento",
                messageText = "Foi um prazer te atender, {{nome_cliente}}! Como foi sua experiência? Adoraríamos seu feedback: {{link_aval}}",
                isEnabled = false
            ))

            // Predecorate appointments
            appointmentDao.insert(Appointment(
                clientName = "Mariana Silva",
                serviceName = "Corte de Cabelo e Hidratação",
                dateStr = "14 DEZ",
                timeStr = "14:30 - 15:30",
                status = "Confirmado",
                professional = "Prof. Cláudio"
            ))
            appointmentDao.insert(Appointment(
                clientName = "Rodrigo Oliveira",
                serviceName = "Design de Barba Premium",
                dateStr = "14 DEZ",
                timeStr = "16:00 - 16:45",
                status = "Pendente",
                professional = "Prof. André"
            ))
            appointmentDao.insert(Appointment(
                clientName = "Juliana Mendes",
                serviceName = "Coloração Completa",
                dateStr = "14 DEZ",
                timeStr = "17:00 - 19:00",
                status = "Confirmado",
                professional = "Prof. Cláudio"
            ))
        }
    }
}
