package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun SaaSSkillGuideScreen(
    viewModel: AgendaViewModel,
    modifier: Modifier = Modifier
) {
    val sections = viewModel.playbookSections
    var searchKeyword by remember { mutableStateOf("") }
    val expandedChapters = remember { mutableStateMapOf<Int, Boolean>() }

    // Pre-expand first section for better UX onboarding
    LaunchedEffect(Unit) {
        expandedChapters[1] = true
    }

    val filteredSections = if (searchKeyword.isEmpty()) {
        sections
    } else {
        sections.filter {
            it.title.contains(searchKeyword, ignoreCase = true) ||
            it.subtitle.contains(searchKeyword, ignoreCase = true) ||
            it.summary.contains(searchKeyword, ignoreCase = true) ||
            it.details.any { text -> text.contains(searchKeyword, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp)
    ) {
        // Applet Header
        Text(
            text = "Guia do Fundador Micro SaaS",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = OnBackgroundDark
        )
        Text(
            text = "Blueprint pragmático focado em validação ultra rápida em 7 dias.",
            style = MaterialTheme.typography.bodyMedium,
            color = SlateOutline,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Filter / Search Input Box
        OutlinedTextField(
            value = searchKeyword,
            onValueChange = { searchKeyword = it },
            placeholder = { Text("Pesquisar partes ou palavras-chave...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = SlateOutline) },
            trailingIcon = if (searchKeyword.isNotEmpty()) {
                {
                    IconButton(onClick = { searchKeyword = "" }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Limpar")
                    }
                }
            } else null,
            modifier = Modifier
                .fillModifierWidth()
                .padding(bottom = 16.dp)
                .testTag("guide_search_bar"),
            shape = RoundedCornerShape(8.dp)
        )

        // Guide List View
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredSections, key = { it.id }) { chapter ->
                val isExpanded = expandedChapters[chapter.id] ?: false

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedChapters[chapter.id] = !isExpanded }
                        .testTag("guide_card_${chapter.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TrustBluePrimary
                                )
                                Text(
                                    text = chapter.subtitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = OnBackgroundDark
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Recolher" else "Expandir",
                                tint = SlateOutline,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = chapter.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateOutline
                        )

                        // Collapsible detailed guidelines
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = SlateOutlineVariant.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(12.dp))

                                chapter.details.forEach { detailText ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BackgroundLight)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = detailText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnBackgroundDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Utility extension preventing horizontal stretch behavior
private fun Modifier.fillModifierWidth(): Modifier = this.fillMaxWidth()
