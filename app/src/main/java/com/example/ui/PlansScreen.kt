package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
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
fun PlansScreen(
    viewModel: AgendaViewModel,
    modifier: Modifier = Modifier
) {
    val isAnnual by viewModel.isAnnual.collectAsState()

    // Pricing rates
    val starterPrice = if (isAnnual) 49 else 59
    val proPrice = if (isAnnual) 97 else 119
    val premiumPrice = if (isAnnual) 197 else 247

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Upper Intro
        Text(
            text = "Escolha o plano ideal para o seu negócio",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = OnBackgroundDark,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
        Text(
            text = "Potencialize sua gestão com ferramentas profissionais automáticas. Alterne ou cancele quando quiser.",
            style = MaterialTheme.typography.bodyMedium,
            color = SlateOutline,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        )

        // Switch Toggle for Billing Period
        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceContainerHigh)
                .clickable { viewModel.toggleBillingPeriod() }
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (!isAnnual) TrustBluePrimary else Color.Transparent)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Mensal",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!isAnnual) Color.White else SlateOutline,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isAnnual) TrustBluePrimary else Color.Transparent)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Anual",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAnnual) Color.White else SlateOutline,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SuccessGreenContainer)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "-20%",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreenOnContainer,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Three Pricing Card Tiers
        // Tier 1: Starter
        PricingCard(
            title = "Starter",
            price = starterPrice,
            desc = "Essencial para quem está começando agora.",
            benefits = listOf(
                "Até 100 agendamentos por mês",
                "1 Unidade de atendimento cadastrada",
                "Lembretes e avisos automáticos",
                "Confirmação fácil via Link Único"
            ),
            isFeatured = false,
            onSelect = {}
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tier 2: Pro (Mais Popular)
        PricingCard(
            title = "Pro",
            price = proPrice,
            desc = "Perfeito para profissionais liberais, clínicas e barbearias.",
            benefits = listOf(
                "Agendamentos ilimitados no mês",
                "Até 3 Unidades inclusas",
                "WhatsApp Automático de verdade",
                "Gestão de Clientes Inteligente (CRM)",
                "Relatórios de ROI Mensal"
            ),
            isFeatured = true,
            onSelect = {}
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tier 3: Premium
        PricingCard(
            title = "Premium",
            price = premiumPrice,
            desc = "Indicado para estéticas, redes e franquias maiores.",
            benefits = listOf(
                "Tudo do plano Pro",
                "Unidades e agendas ilimitadas",
                "Relatórios Customizados",
                "Painel Administrativo centralizado",
                "Suporte VIP prioritário 24/7"
            ),
            isFeatured = false,
            onSelect = {}
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Payment details & Guarantee box
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Garantia e Segurança",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Segurança Criptografada",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark
                        )
                        Text(
                            text = "Processado de forma segura e imediata via PIX e Cartão de Crédito.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateOutline
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sem multas ou carências",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark
                        )
                        Text(
                            text = "Cancele ou faça alteração de plano quando desejar, sem burocracia ou taxas adicionais.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateOutline
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PricingCard(
    title: String,
    price: Int,
    desc: String,
    benefits: List<String>,
    isFeatured: Boolean,
    onSelect: () -> Unit
) {
    val containerColor = if (isFeatured) SurfaceContainerLowest else SurfaceContainerLowest
    val borderColor = if (isFeatured) TrustBluePrimary else SlateOutlineVariant.copy(alpha = 0.5f)
    val borderWidth = if (isFeatured) 2.dp else 1.dp

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .testTag("pricing_card_$title")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = OnBackgroundDark
                )

                if (isFeatured) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(TrustBlueContainer)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "MAIS POPULAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = SlateOutline
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "R$ $price",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = if (isFeatured) TrustBluePrimary else OnBackgroundDark
                )
                Text(
                    text = " / mês",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateOutline,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SlateOutlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            benefits.forEach { benefit ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Sim",
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = benefit,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnBackgroundDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFeatured) TrustBluePrimary else Color.Transparent,
                    contentColor = if (isFeatured) Color.White else TrustBluePrimary
                ),
                shape = RoundedCornerShape(8.dp),
                border = if (isFeatured) null else ButtonDefaults.outlinedButtonBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isFeatured) "Começar com Pro Já" else "Agendar Demonstração",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
