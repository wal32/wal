package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.Appointment
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: AgendaViewModel,
    appointments: List<Appointment>,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAppointmentForAction by remember { mutableStateOf<Appointment?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Welcome Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bem-vindo, Business Pro",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                    Text(
                        text = "Sua agenda inteligente de hoje.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateOutline
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = TrustBluePrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .testTag("new_booking_btn")
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Novo",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Novo", color = Color.White)
                }
            }

            // Metrics Bento Grid Simulation
            MetricsSegment(appointments = appointments)

            Spacer(modifier = Modifier.height(24.dp))

            // Main Content Area: Appointments & Recent Actions (2 Columns on wider tablets if supported)
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Next appointments Card container
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Próximos Atendimentos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SurfaceContainerHigh)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Hoje",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TrustBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (appointments.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Sem agendamentos",
                                        tint = SlateOutlineVariant,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Nenhum agendimento cadastrado",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateOutline
                                    )
                                    Text(
                                        text = "Toque em Novo para começar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateOutlineVariant
                                    )
                                }
                            }
                        } else {
                            appointments.forEach { appointment ->
                                AppointmentItemRow(
                                    appointment = appointment,
                                    onClick = { selectedAppointmentForAction = appointment }
                                )
                                HorizontalDivider(
                                    color = SlateOutlineVariant.copy(alpha = 0.3f),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Recent Activity and Proactive CTA segment
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Impulsione Vendas Advertising Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TrustBluePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .clickable { viewModel.setScreen(Screen.Automations) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Sucesso",
                                    tint = SuccessGreenContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Impulsione Suas Vendas",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Envie lembretes e confirmações totalmente automáticas pelo seu WhatsApp e reduza as faltas de última hora em até 40%!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Configurar Automação ->",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreenContainer
                            )
                        }
                    }

                    // Activity Logs
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Atividade Recente",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            ActivityLogRow(
                                title = "Agendamento Criado",
                                desc = "Pedro Rocha via WhatsApp",
                                time = "há 5 minutos",
                                color = TrustBlueContainer
                            )
                            ActivityLogRow(
                                title = "Status Atualizado",
                                desc = "Mariana Silva confirmou por WhatsApp",
                                time = "há 12 minutos",
                                color = SuccessGreen
                            )
                            ActivityLogRow(
                                title = "Pagamento Recebido",
                                desc = "R$ 147,00 de Juliana Mendes via PIX",
                                time = "há 45 minutos",
                                color = SuccessGreen
                            )
                        }
                    }
                }
            }
        }

        // Add Booking Dialog
        if (showAddDialog) {
            AddAppointmentDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, service, date, time, prof ->
                    viewModel.addAppointment(name, service, date, time, prof)
                    showAddDialog = false
                }
            )
        }

        // Action Sheet / Details Dialog for single appointment
        selectedAppointmentForAction?.let { appointment ->
            AppointmentActionDialog(
                appointment = appointment,
                onDismiss = { selectedAppointmentForAction = null },
                onConfirm = {
                    viewModel.updateAppointmentStatus(appointment, "Confirmado")
                    selectedAppointmentForAction = null
                },
                onCancel = {
                    viewModel.updateAppointmentStatus(appointment, "Cancelado")
                    selectedAppointmentForAction = null
                },
                onDelete = {
                    viewModel.deleteAppointment(appointment)
                    selectedAppointmentForAction = null
                }
            )
        }
    }
}

@Composable
fun MetricsSegment(appointments: List<Appointment>) {
    val total = appointments.size
    val confirmados = appointments.count { it.status == "Confirmado" }
    val pendentes = appointments.count { it.status == "Pendente" }

    // Estimating R$ 120 per appointment
    val totalEstimatedRevenue = confirmados * 120.0 + pendentes * 80.0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column (Total / Pending)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Total Hoje",
                value = total.toString(),
                subtitle = "Agendamentos",
                icon = Icons.Default.DateRange,
                containerColor = TrustBlueOnContainer,
                contentColor = TrustBluePrimary
            )
            MetricCard(
                title = "Pendentes",
                value = pendentes.toString(),
                subtitle = "Aguardando confirmação",
                icon = Icons.Default.Clear,
                containerColor = SurfaceContainerHigh,
                contentColor = OnBackgroundDark
            )
        }

        // Right Column (Revenue / No-show)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Faturamento",
                value = "R$ ${totalEstimatedRevenue.toInt()}",
                subtitle = "Receita Estimada",
                icon = Icons.Default.Check,
                containerColor = SuccessGreenContainer,
                contentColor = SuccessGreenOnContainer
            )
            MetricCard(
                title = "Confirmados",
                value = confirmados.toString(),
                subtitle = "Confirmados via WhatsApp",
                icon = Icons.Default.CheckCircle,
                containerColor = SurfaceContainerHighest,
                contentColor = SuccessGreen
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor.copy(alpha = 0.8f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun AppointmentItemRow(
    appointment: Appointment,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Date Badge container
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = appointment.dateStr.split(" ").getOrElse(1) { "DEZ" },
                        style = MaterialTheme.typography.labelSmall,
                        color = TrustBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = appointment.dateStr.split(" ").getOrNull(0) ?: "14",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnBackgroundDark,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = appointment.clientName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark
                )
                Text(
                    text = appointment.serviceName,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateOutline
                )
                Text(
                    text = appointment.timeStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = TrustBluePrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Status Badge container
        val badgeBg = when (appointment.status) {
            "Confirmado" -> SuccessGreenContainer
            "Cancelado" -> Color(0xFFFFDAD6)
            else -> SurfaceContainerHigh
        }
        val badgeTextColor = when (appointment.status) {
            "Confirmado" -> SuccessGreenOnContainer
            "Cancelado" -> Color(0xFFBA1A1A)
            else -> SlateOutline
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(badgeBg)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = appointment.status,
                style = MaterialTheme.typography.labelSmall,
                color = badgeTextColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ActivityLogRow(
    title: String,
    desc: String,
    time: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp, end = 8.dp)
                .size(8.dp)
                .background(color, CircleShape)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundDark
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = SlateOutline
            )
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = SlateOutlineVariant
            )
        }
    }
}

@Composable
fun AddAppointmentDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, service: String, date: String, time: String, professional: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var service by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("14 DEZ") }
    var time by remember { mutableStateOf("15:00 - 16:00") }
    var professional by remember { mutableStateOf("Prof. Cláudio") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Criar Novo Agendamento",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Cliente") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = service,
                    onValueChange = { service = it },
                    label = { Text("Serviço") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Data (ex: 14 DEZ)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Horário (ex: 15:00 - 16:00)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = professional,
                    onValueChange = { professional = it },
                    label = { Text("Profissional / Atendente") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", color = SlateOutline)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotEmpty() && service.isNotEmpty()) {
                                onAdd(name, service, date, time, professional)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TrustBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Criar", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AppointmentActionDialog(
    appointment: Appointment,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = appointment.clientName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark
                )
                Text(
                    text = "${appointment.serviceName} • ${appointment.timeStr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateOutline
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Ações Rápidas:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Presença", color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Marcar como Cancelado", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = SlateOutlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBA1A1A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Excluir Agendamento")
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Fechar", color = SlateOutline)
                }
            }
        }
    }
}
