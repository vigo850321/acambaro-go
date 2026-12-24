package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.BusinessPanelState
import com.example.ui.components.BusinessBottomBar
import com.example.ui.components.BusinessTab
import com.example.ui.components.PillBadge
import com.example.ui.components.formatMxn
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream
import java.util.Locale

private enum class PayFilter(val label: String) {
    ALL("Todos"),
    EFECTIVO("Efectivo"),
    SPEI("SPEI")
}

@Composable
fun BusinessBalanceScreen(
    state: BusinessPanelState,
    onBuyBoostPackage: (String) -> Unit = {},
    isProcessingPayment: Boolean = false,
    onNavigateTab: (BusinessTab) -> Unit
) {
    var activeFilter by remember { mutableStateOf(PayFilter.ALL) }

    val filteredToday = remember(state.deliveredToday, activeFilter) {
        state.deliveredToday.filter { entry ->
            when (activeFilter) {
                PayFilter.ALL -> true
                PayFilter.EFECTIVO -> entry.paymentType.equals("Efectivo", ignoreCase = true)
                PayFilter.SPEI -> entry.paymentType.equals("SPEI", ignoreCase = true)
            }
        }
    }

    val efectivoCount = remember(state.deliveredToday) {
        state.deliveredToday.count { it.paymentType.equals("Efectivo", ignoreCase = true) }
    }
    val speiCount = remember(state.deliveredToday) {
        state.deliveredToday.count { it.paymentType.equals("SPEI", ignoreCase = true) }
    }
    val todayTotal = remember(state.deliveredToday) {
        state.deliveredToday.sumOf { it.amount }
    }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BusinessBottomBar(
                currentTab = BusinessTab.BALANCE,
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
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Balance de ventas",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnPrimaryWhite
                        )
                        PillBadge(
                            text = "0% comisión",
                            backgroundColor = BrandOrange,
                            contentColor = OnBrandOrange
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = OnPrimaryWhite.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ventas de la semana (100% para tu local)",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryContainer
                            )
                            Text(
                                text = formatMxn(state.weeklySales),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                color = OnPrimaryWhite
                            )
                            Text(
                                text = "Comisión Acámbaro Go: \$0.00 MXN · ${state.weeklyOrderCount} pedidos",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryContainer
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Weekly Payout CLABE Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Depósito semanal a CLABE",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            PillBadge(
                                text = "Cada lunes",
                                backgroundColor = PrimaryContainer,
                                contentColor = OnPrimaryContainer
                            )
                        }
                        Text(
                            text = "CLABE terminación ${state.clabeEnding} (${state.bankName}) · Próximo corte: domingo 23:59",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Por depositar (SPEI)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatMxn(state.pendingDepositAmount),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }

                // Today's Breakdown
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Desglose de hoy",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PillBadge(
                            text = "${String.format(Locale.US, "$%.2f", todayTotal)} · ${state.deliveredToday.size} pedidos",
                            backgroundColor = PrimaryContainer,
                            contentColor = OnPrimaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PayFilter.entries.forEach { filter ->
                            val isSelected = activeFilter == filter
                            val count = when (filter) {
                                PayFilter.ALL -> state.deliveredToday.size
                                PayFilter.EFECTIVO -> efectivoCount
                                PayFilter.SPEI -> speiCount
                            }
                            Surface(
                                onClick = { activeFilter = filter },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) PrimaryGreen else SurfaceContainerLowest,
                                border = if (isSelected) null else BorderStroke(1.dp, OutlineVariantSage),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("balance_filter_${filter.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${filter.label} ($count)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (isSelected) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    filteredToday.forEach { entry ->
                        val isSpei = entry.paymentType.equals("SPEI", ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PillBadge(
                                            text = entry.paymentType,
                                            backgroundColor = if (isSpei) SecondaryContainer else SurfaceContainer,
                                            contentColor = if (isSpei) OnSecondaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (entry.hasEvidence) {
                                            PillBadge(
                                                text = "Evidencia ✓",
                                                backgroundColor = PrimaryContainer,
                                                contentColor = OnPrimaryContainer
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Pedido ${entry.id} · ${entry.customerName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${entry.timeLabel} · ${entry.riderName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = String.format(Locale.US, "$%.2f", entry.amount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryGreen,
                                        textAlign = TextAlign.End
                                    )
                                    Text(
                                        text = "Comisión: \$0.00",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Settlement History
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Historial de liquidaciones",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    state.settlements.forEach { settlement ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = settlement.periodTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = settlement.depositSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "$%,.2f", settlement.amount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryGreen
                                    )
                                    PillBadge(
                                        text = settlement.statusLabel,
                                        backgroundColor = PrimaryContainer,
                                        contentColor = OnPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
                // Boost & Membership Packages (server-verified card payment)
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
                        Text(
                            text = "Paquetes de Impulso y Membresías",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Activa visibilidad destacada en Inicio. El beneficio se habilita automáticamente al confirmarse el pago con tarjeta.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = { onBuyBoostPackage("impulso_semanal") },
                                enabled = !isProcessingPayment,
                                shape = RoundedCornerShape(16.dp),
                                color = PrimaryContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Impulso 7 días", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PrimaryGreen)
                                    Text("\$99.00 MXN", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PrimaryGreen)
                                }
                            }
                            Surface(
                                onClick = { onBuyBoostPackage("impulso_mensual") },
                                enabled = !isProcessingPayment,
                                shape = RoundedCornerShape(16.dp),
                                color = SecondaryContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Socio Go 30 días", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = OnSecondaryContainer)
                                    Text("\$299.00 MXN", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = OnSecondaryContainer)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
