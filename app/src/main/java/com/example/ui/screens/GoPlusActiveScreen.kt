package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GoPlusPlan
import com.example.model.GoPlusState
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CircularBackButton
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
import com.example.ui.components.formatMxn
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun GoPlusActiveScreen(
    goPlus: GoPlusState,
    onBack: () -> Unit,
    onOpenRewards: () -> Unit,
    onSwitchToAnnual: () -> Unit,
    onPauseMembership: () -> Unit,
    onNavigateTab: (CustomerTab) -> Unit
) {
    var supportDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AcambaroBottomBar(
                currentTab = CustomerTab.PROFILE,
                onTabSelected = onNavigateTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Surface(
                color = PrimaryGreen,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            CircularBackButton(onClick = onBack, border = null)
                            Column {
                                Text("Acámbaro Go Plus", style = MaterialTheme.typography.headlineMedium, color = OnPrimaryWhite)
                                Text(
                                    "${goPlus.plan.label} · ${goPlus.plan.formattedPrice}${goPlus.plan.periodLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryContainer
                                )
                            }
                        }
                        PillBadge(
                            text = "Activa",
                            backgroundColor = BrandOrange,
                            contentColor = OnBrandOrange
                        )
                    }

                    // Savings Highlight
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = OnPrimaryWhite.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Ahorro acumulado este mes", style = MaterialTheme.typography.labelSmall, color = PrimaryContainer)
                                Text(formatMxn(goPlus.monthlySavings), style = MaterialTheme.typography.displaySmall, color = OnPrimaryWhite)
                                Text(
                                    "Próxima renovación: ${goPlus.renewalDate} (${goPlus.paymentMethod})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryContainer
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(BrandOrange, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = null,
                                    tint = OnBrandOrange,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Free deliveries counter
                val exhausted = goPlus.isFreeDeliveryExhausted
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(2.dp, if (exhausted) SecondaryTerracotta else PrimaryGreen),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Envíos gratis incluidos", style = MaterialTheme.typography.titleMedium)
                            PillBadge(
                                text = if (exhausted) {
                                    "0 de ${goPlus.freeDeliveriesTotal} · Agotado"
                                } else {
                                    "${goPlus.freeDeliveriesRemaining} de ${goPlus.freeDeliveriesTotal} disponibles"
                                },
                                backgroundColor = if (exhausted) com.example.ui.theme.SecondaryContainer else PrimaryContainer,
                                contentColor = if (exhausted) SecondaryTerracotta else PrimaryGreen
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val used = (goPlus.freeDeliveriesTotal - goPlus.freeDeliveriesRemaining).coerceIn(0, goPlus.freeDeliveriesTotal)
                            repeat(goPlus.freeDeliveriesTotal) { index ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .clip(CircleShape)
                                        .background(if (index < used) SurfaceContainerHigh else PrimaryGreen)
                                )
                            }
                        }

                        Text(
                            text = if (exhausted) {
                                "Alcanzaste el límite de ${goPlus.freeDeliveriesTotal} envíos gratis. Se cobrará el envío normal hasta tu próxima renovación (${goPlus.renewalDate})."
                            } else {
                                "Válidos en Zona 1 y Zona 2 (compra mínima \$120 MXN; Zona 3 paga diferencia; no acumulables; no aplica en Moto-taxi)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (exhausted) SecondaryTerracotta else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Active Benefits
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Tus beneficios activos", style = MaterialTheme.typography.titleMedium)

                        BenefitRow(
                            icon = Icons.Filled.Savings,
                            iconTint = PrimaryGreen,
                            bg = PrimaryContainer.copy(alpha = 0.55f),
                            title = "\$0 cuota de servicio",
                            subtitle = "Aplicado automático en cada pedido",
                            trailingText = "Activo"
                        )
                        BenefitRow(
                            icon = Icons.Filled.Bolt,
                            iconTint = SecondaryTerracotta,
                            bg = SurfaceContainerLow,
                            title = "Prioridad en hora pico",
                            subtitle = "Asignación preferente de repartidor",
                            trailingText = "Activo"
                        )
                        BenefitRow(
                            icon = Icons.Filled.CardGiftcard,
                            iconTint = SecondaryTerracotta,
                            bg = SurfaceContainerLow,
                            title = "Rasca y Gana exclusivo",
                            subtitle = "Cupón semanal: \$20 OFF en Antojitos",
                            actionLabel = "Ver",
                            actionBg = BrandOrange,
                            actionFg = OnBrandOrange,
                            onAction = onOpenRewards
                        )
                        BenefitRow(
                            icon = Icons.Filled.SupportAgent,
                            iconTint = PrimaryGreen,
                            bg = SurfaceContainerLow,
                            title = "Soporte prioritario WhatsApp",
                            subtitle = "Lun–Dom 9:00–21:00",
                            actionLabel = "Abrir",
                            actionBg = PrimaryGreen,
                            actionFg = OnPrimaryWhite,
                            onAction = { supportDialog = true }
                        )
                    }
                }

                // Subscription management
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (goPlus.plan != GoPlusPlan.ANUAL) {
                            Surface(
                                onClick = onSwitchToAnnual,
                                shape = RoundedCornerShape(999.dp),
                                color = PrimaryGreen,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("go_plus_switch_annual_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Upgrade, null, tint = OnPrimaryWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        "Cambiar a Plan Anual (\$990/año)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnPrimaryWhite
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = onPauseMembership,
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceContainer,
                            border = BorderStroke(1.dp, OutlineVariantSage),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("go_plus_pause_button")
                        ) {
                            Text(
                                "Pausar o cancelar renovación",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 13.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (supportDialog) {
        AlertDialog(
            onDismissRequest = { supportDialog = false },
            title = { Text("Soporte prioritario Go Plus") },
            text = { Text("Tu línea preferente de WhatsApp está disponible de lunes a domingo de 9:00 a 21:00 hrs.") },
            confirmButton = {
                TextButton(onClick = { supportDialog = false }) {
                    Text("Entendido", color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun BenefitRow(
    icon: ImageVector,
    iconTint: Color,
    bg: Color,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    actionLabel: String? = null,
    actionBg: Color = PrimaryGreen,
    actionFg: Color = OnPrimaryWhite,
    onAction: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = if (bg == SurfaceContainerLow) BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (trailingText != null) {
                Text(
                    trailingText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryGreen
                )
            } else if (actionLabel != null && onAction != null) {
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(999.dp),
                    color = actionBg
                ) {
                    Text(
                        actionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = actionFg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
