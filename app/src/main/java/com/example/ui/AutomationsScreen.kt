package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AutomationTemplate
import com.example.ui.theme.*

@Composable
fun AutomationsScreen(
    viewModel: AgendaViewModel,
    templates: List<AutomationTemplate>,
    modifier: Modifier = Modifier
) {
    val isSendModalOpen by viewModel.isSendModalOpen.collectAsState()
    val testSendingStatus by viewModel.testSendingStatus.collectAsState()

    var showEditDialogForTemplate by remember { mutableStateOf<AutomationTemplate?>(null) }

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
            // Screen Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Piloto Automático WhatsApp",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                    Text(
                        text = "Engajamento e avisos no automático.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateOutline
                    )
                }

                // Connection status badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SuccessGreenContainer.copy(alpha = 0.3f))
                        .border(1.dp, SuccessGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SuccessGreen, RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Zap Ativo",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreenOnContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Grid of trigger templates
            templates.forEach { template ->
                TemplateItemCard(
                    template = template,
                    onToggle = { viewModel.toggleTemplate(template) },
                    onEdit = { showEditDialogForTemplate = template },
                    onTest = { viewModel.openSendModal() }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Variables Help Box
            Card(
                colors = CardDefaults.cardColors(containerColor = TrustBlueOnContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Variáveis Dinâmicas Disponíveis",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TrustBluePrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Adicione estes termos exatos para que nosso robô os substitua na hora de enviar:",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackgroundDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VariableTag("{{nome_cliente}}")
                        VariableTag("{{data}}")
                        VariableTag("{{hora}}")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VariableTag("{{unidade}}")
                        VariableTag("{{link_cancelar}}")
                    }
                }
            }

            // Cloud API Active Connection Box
            Card(
                colors = CardDefaults.cardColors(containerColor = SuccessGreenContainer.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 48.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Instância AgendaZap Ativa",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                    Text(
                        text = "Conectado via pareamento QR Code. Seus disparos estão saindo normalmente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateOutline,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { /* simulated action */ }) {
                        Text("Reconectar WhatsApp", color = Color(0xFFBA1A1A), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Floating Action Button to trigger Simulated Send popup
        FloatingActionButton(
            onClick = { viewModel.openSendModal() },
            containerColor = TrustBlueContainer,
            contentColor = Color.White,
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("test_trigger_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Testar")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Testar Envio", fontWeight = FontWeight.Bold)
            }
        }

        // Edit Template Dialog
        showEditDialogForTemplate?.let { template ->
            EditTemplateDialog(
                template = template,
                onDismiss = { showEditDialogForTemplate = null },
                onSave = { newMsg ->
                    viewModel.updateTemplateText(template.id, newMsg)
                    showEditDialogForTemplate = null
                }
            )
        }

        // Simulated WhatsApp Send Modal Dialog
        if (isSendModalOpen) {
            SimulatedSendDialog(
                status = testSendingStatus,
                templates = templates,
                onDismiss = { viewModel.closeSendModal() },
                onSendTrigger = { phone, tempId ->
                    viewModel.simulateSendWhatsApp(phone, tempId)
                }
            )
        }
    }
}

@Composable
fun TemplateItemCard(
    template: AutomationTemplate,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onTest: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (template.isEnabled) TrustBlueContainer.copy(alpha = 0.15f)
                                else SlateOutlineVariant.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (template.isEnabled) Icons.Default.CheckCircle else Icons.Default.Refresh,
                            contentDescription = null,
                            tint = if (template.isEnabled) TrustBluePrimary else SlateOutline
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = template.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark
                        )
                        Text(
                            text = template.triggerType,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateOutline
                        )
                    }
                }

                // Switch Toggle
                Switch(
                    checked = template.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SuccessGreen,
                        uncheckedThumbColor = SlateOutline,
                        uncheckedTrackColor = SurfaceContainerHigh
                    ),
                    modifier = Modifier.testTag("switch_${template.id}")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Message container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(BackgroundLight)
                    .border(
                        1.dp,
                        if (template.isEnabled) SlateOutlineVariant.copy(alpha = 0.5f)
                        else SlateOutlineVariant.copy(alpha = 0.2f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = "\"${template.messageText}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = if (template.isEnabled) OnBackgroundDark else SlateOutline
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Buttons container
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TrustBluePrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }

                IconButton(
                    onClick = onTest,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Simular Envio",
                        tint = TrustBluePrimary
                    )
                }
            }
        }
    }
}

@Composable
fun VariableTag(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerLow)
            .border(1.dp, SlateOutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnBackgroundDark,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EditTemplateDialog(
    template: AutomationTemplate,
    onDismiss: () -> Unit,
    onSave: (newMsg: String) -> Unit
) {
    var editedText by remember { mutableStateOf(template.messageText) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Editar Automação",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark
                )
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateOutline
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    label = { Text("Mensagem WhatsApp") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Variables Quick Helper inside edit box
                Text(
                    text = "Variáveis: {{nome_cliente}} | {{data}} | {{hora}}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrustBluePrimary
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
                        onClick = { onSave(editedText) },
                        colors = ButtonDefaults.buttonColors(containerColor = TrustBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Salvar", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedSendDialog(
    status: TestSendStatus,
    templates: List<AutomationTemplate>,
    onDismiss: () -> Unit,
    onSendTrigger: (phone: String, templateId: String) -> Unit
) {
    var selectedTemplateIndex by remember { mutableStateOf(0) }
    var phoneNo by remember { mutableStateOf("(11) 99999-9999") }
    val selectedTemplate = templates.getOrNull(selectedTemplateIndex)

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
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Simulação WhatsApp",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedVisibility(visible = status == TestSendStatus.Idle) {
                    Column {
                        Text(
                            text = "Insira um número para testar nossa API de integração. Simularemos o recebimento da mensagem correspondente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateOutline
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = phoneNo,
                            onValueChange = { phoneNo = it },
                            label = { Text("Número de Destino") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Selecione o Gatilho para Testar:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        templates.forEachIndexed { idx, temp ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTemplateIndex = idx }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedTemplateIndex == idx,
                                    onClick = { selectedTemplateIndex = idx }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = temp.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnBackgroundDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { selectedTemplate?.let { onSendTrigger(phoneNo, it.id) } },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Enviar", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enviar Mensagem Teste", color = Color.White)
                        }
                    }
                }

                AnimatedVisibility(visible = status == TestSendStatus.Sending) {
                    Column(
                        modifier = Modifier.padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = TrustBluePrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "AgendaZap API transmitindo disparo...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackgroundDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Simulando Gateway WhatsApp Cloud",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateOutline
                        )
                    }
                }

                AnimatedVisibility(visible = status == TestSendStatus.Sent) {
                    Column(
                        modifier = Modifier
                            .padding(vertical = 24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Sucesso",
                            tint = SuccessGreen,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Mensagem Enviada!",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnBackgroundDark,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Preview of the simulation results in a real WhatsApp looking box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE1F5FE))
                                .border(1.dp, Color(0xFF0288D1).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "+55 $phoneNo",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF01579B)
                                    )
                                    Text(
                                        text = "agora",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF01579B).copy(alpha = 0.6f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = selectedTemplate?.messageText
                                        ?.replace("{{nome_cliente}}", "Pedro")
                                        ?.replace("{{data}}", "15 DEZ")
                                        ?.replace("{{hora}}", "14:30")
                                        ?.replace("{{unidade}}", "Estética Bela")
                                        ?.replace("{{link_cancelar}}", "agnd.zap/x9p")
                                        ?.replace("{{link_aval}}", "g.page/belavist/aval")
                                        ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF01579B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
