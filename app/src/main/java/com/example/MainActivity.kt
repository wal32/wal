package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val agendaViewModel: AgendaViewModel = viewModel()
        AgendaZapApp(agendaViewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaZapApp(viewModel: AgendaViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val appointments by viewModel.appointments.collectAsState()
    val templates by viewModel.templates.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (currentScreen) {
                            Screen.Dashboard -> "AGENDAZAP"
                            Screen.Automations -> "AUTOMAÇÃO ZAP"
                            Screen.Plans -> "NOSSOS PLANOS"
                            Screen.SaaSSkillGuide -> "BLUEPRINT SAAS"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == Screen.Dashboard,
                    onClick = { viewModel.setScreen(Screen.Dashboard) },
                    icon = { Icon(imageVector = Icons.Default.DateRange, contentDescription = "Dashboard") },
                    label = { Text("Agenda") },
                    modifier = Modifier.testTag("nav_tab_dashboard")
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Automations,
                    onClick = { viewModel.setScreen(Screen.Automations) },
                    icon = { Icon(imageVector = Icons.Default.Send, contentDescription = "Automação") },
                    label = { Text("Automação") },
                    modifier = Modifier.testTag("nav_tab_automations")
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Plans,
                    onClick = { viewModel.setScreen(Screen.Plans) },
                    icon = { Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = "Planos") },
                    label = { Text("Planos") },
                    modifier = Modifier.testTag("nav_tab_plans")
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.SaaSSkillGuide,
                    onClick = { viewModel.setScreen(Screen.SaaSSkillGuide) },
                    icon = { Icon(imageVector = Icons.Default.Info, contentDescription = "Manual") },
                    label = { Text("Fórmula SaaS") },
                    modifier = Modifier.testTag("nav_tab_guide")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.Dashboard -> DashboardScreen(
                    viewModel = viewModel,
                    appointments = appointments
                )
                Screen.Automations -> AutomationsScreen(
                    viewModel = viewModel,
                    templates = templates
                )
                Screen.Plans -> PlansScreen(viewModel = viewModel)
                Screen.SaaSSkillGuide -> SaaSSkillGuideScreen(viewModel = viewModel)
            }
        }
    }
}
