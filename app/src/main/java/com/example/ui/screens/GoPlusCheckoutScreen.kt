package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GoPlusPlan
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CircularBackButton
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun GoPlusCheckoutScreen(
    onBack: () -> Unit,
    onActivatePlan: (GoPlusPlan, String) -> Unit,
    onNavigateTab: (CustomerTab) -> Unit
) {
    var selectedPlan by remember { mutableStateOf(GoPlusPlan.MENSUAL) }
    var selectedPayment by remember { mutableStateOf("SPEI") }

    val benefits = listOf(
        "4 envíos gratis al mes en locales en Zona 1 y Zona 2 (compra mínima \$120 MXN; no aplica en Moto-taxi).",
        "\$0 cuota de servicio en todos tus pedidos del mes.",
        "Prioridad en hora pico para asignación de repartidor.",
        "Cupones exclusivos Rasca y Gana cada semana.",
        "Soporte prioritario por WhatsApp (Lun–Dom 9:00–21:00)."
    )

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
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
                            Text("Ahorra en cada pedido local", style = MaterialTheme.typography.labelSmall, color = PrimaryContainer)
                        }
                    }
                    PillBadge(
                        text = "¡Ya disponible!",
                        backgroundColor = BrandOrange,
                        contentColor = OnBrandOrange
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Plan Selector
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Elige tu plan", style = MaterialTheme.typography.titleMedium)
                            Text("IVA incluido", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
                        }

                        PlanCard(
                            title = "Plan Mensual",
                            subtitle = "Renovación cada mes · Sin plazo forzoso",
                            price = "\$99",
                            period = "/mes",
                            badge = null,
                            selected = selectedPlan == GoPlusPlan.MENSUAL,
                            onClick = { selectedPlan = GoPlusPlan.MENSUAL }
                        )
                        PlanCard(
                            title = "Plan Anual",
                            subtitle = "Equivale a \$82.50 MXN al mes",
                            price = "\$990",
                            period = "/año",
                            badge = "2 meses gratis",
                            selected = selectedPlan == GoPlusPlan.ANUAL,
                            onClick = { selectedPlan = GoPlusPlan.ANUAL }
                        )
                    }
                }

                // Benefits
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
                        Text("Qué incluye tu membresía", style = MaterialTheme.typography.titleMedium)
                        benefits.forEach { text ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(20.dp)
                                )
                                Text(text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                // Payment Method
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
                        Text("Método de pago", style = MaterialTheme.typography.titleMedium)
                        GoPlusPayRow("Transferencia SPEI", Icons.Filled.AccountBalance, selectedPayment == "SPEI") {
                            selectedPayment = "SPEI"
                        }
                        GoPlusPayRow("Efectivo en tu próximo pedido", Icons.Filled.Payments, selectedPayment == "Efectivo") {
                            selectedPayment = "Efectivo"
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceContainer,
                            border = BorderStroke(1.dp, OutlineVariantSage),
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.CreditCard, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Tarjeta: próximamente",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Summary
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Acámbaro Go Plus (${selectedPlan.label})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(selectedPlan.formattedPrice, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Cuota de activación",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("\$0.00 MXN", style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = OutlineVariantSage)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total (IVA incluido)", style = MaterialTheme.typography.headlineMedium)
                            Text(selectedPlan.formattedPrice, style = MaterialTheme.typography.headlineMedium, color = PrimaryGreen)
                        }
                    }
                }

                PrimaryOrangeButton(
                    text = "Activar Acámbaro Go Plus · ${selectedPlan.formattedPrice}",
                    leadingIcon = Icons.Filled.WorkspacePremium,
                    testTag = "go_plus_activate_button",
                    onClick = { onActivatePlan(selectedPlan, selectedPayment) }
                )
            }
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    subtitle: String,
    price: String,
    period: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) PrimaryContainer else SurfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) PrimaryGreen else OutlineVariantSage
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                RadioButton(
                    selected = selected,
                    onClick = onClick,
                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                        )
                        if (badge != null) {
                            PillBadge(
                                text = badge,
                                backgroundColor = BrandOrange,
                                contentColor = OnBrandOrange
                            )
                        }
                    }
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    price,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    period,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GoPlusPayRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) PrimaryGreen else OutlineVariantSage
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(icon, null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.bodyMedium)
            }
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
            )
        }
    }
}
