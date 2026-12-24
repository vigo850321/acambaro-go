package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.OrderRecord
import com.example.model.ServiceType
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
import com.example.ui.components.RemoteImage
import com.example.ui.components.formatMxn
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun OrdersHistoryScreen(
    orders: List<OrderRecord>,
    onOpenTracking: () -> Unit,
    onReorderBusiness: () -> Unit,
    onOpenMandado: () -> Unit,
    onOpenMototaxi: () -> Unit,
    onSubmitReview: (String) -> Unit,
    onNavigateTab: (CustomerTab) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<ServiceType?>(null) }

    val filteredOrders = remember(orders, selectedFilter) {
        if (selectedFilter == null) orders else orders.filter { it.serviceType == selectedFilter }
    }
    val activeOrders = filteredOrders.filter { it.isActive }
    val historyOrders = filteredOrders.filter { !it.isActive }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = SurfaceContainerLowest, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text("Mis pedidos", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Pedidos, mandados y viajes en Moto-taxi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.7f))
                }
            }
        },
        bottomBar = {
            AcambaroBottomBar(
                currentTab = CustomerTab.ORDERS,
                onTabSelected = onNavigateTab
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipButton("Todos", selectedFilter == null) { selectedFilter = null }
                    FilterChipButton("Pedidos", selectedFilter == ServiceType.ORDER) { selectedFilter = ServiceType.ORDER }
                    FilterChipButton("Mandados", selectedFilter == ServiceType.MANDADO) { selectedFilter = ServiceType.MANDADO }
                    FilterChipButton(
                        label = "Moto-taxi",
                        selected = selectedFilter == ServiceType.MOTOTAXI,
                        icon = Icons.Filled.SportsMotorsports
                    ) { selectedFilter = ServiceType.MOTOTAXI }
                }
            }

            if (activeOrders.isNotEmpty()) {
                item {
                    Text("En curso", style = MaterialTheme.typography.titleMedium)
                }
                items(activeOrders, key = { "active_${it.id}" }) { order ->
                    ActiveOrderCard(order = order, onOpenTracking = onOpenTracking)
                }
            }

            item {
                Text("Historial", style = MaterialTheme.typography.titleMedium)
            }

            items(historyOrders, key = { it.id }) { order ->
                HistoryOrderCard(
                    order = order,
                    onReorder = {
                        when (order.serviceType) {
                            ServiceType.ORDER -> onReorderBusiness()
                            ServiceType.MANDADO -> onOpenMandado()
                            ServiceType.MOTOTAXI -> onOpenMototaxi()
                        }
                    },
                    onSubmitReview = { onSubmitReview(order.id) }
                )
            }
        }
    }
}

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) PrimaryGreen else SurfaceContainerLowest,
        border = if (selected) null else BorderStroke(1.dp, OutlineVariantSage)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) OnPrimaryWhite else SecondaryTerracotta,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) OnPrimaryWhite else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ActiveOrderCard(
    order: OrderRecord,
    onOpenTracking: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(2.dp, BrandOrange),
        shadowElevation = 4.dp,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        order.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PillBadge(
                    text = order.statusBadge,
                    backgroundColor = SecondaryContainer,
                    contentColor = SecondaryTerracotta
                )
            }
            Text(
                "${order.itemsSummary} · ${formatMxn(order.total)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                onClick = onOpenTracking,
                shape = RoundedCornerShape(999.dp),
                color = PrimaryGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("orders_open_tracking_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = OnPrimaryWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        "Ver seguimiento en vivo",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnPrimaryWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryOrderCard(
    order: OrderRecord,
    onReorder: () -> Unit,
    onSubmitReview: () -> Unit
) {
    var reviewText by remember { mutableStateOf("") }
    val showReviewBox = order.id == "#AG-1035"

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = if (order.serviceType == ServiceType.MOTOTAXI) 2.dp else 1.dp,
            color = if (order.serviceType == ServiceType.MOTOTAXI) PrimaryGreen.copy(alpha = 0.35f) else OutlineVariantSage.copy(alpha = 0.6f)
        ),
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (order.serviceType == ServiceType.MOTOTAXI) {
                            PillBadge(
                                text = "Moto-taxi",
                                backgroundColor = BrandOrange,
                                contentColor = OnBrandOrange
                            )
                        } else if (order.serviceType == ServiceType.MANDADO) {
                            PillBadge(text = "Mandado")
                        }
                        Text(order.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        order.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (order.hasEvidence) {
                    PillBadge(text = "Evidencia ✓")
                } else if (order.rating != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Calificación",
                            tint = SecondaryTerracotta,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("${order.rating}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Text(
                order.itemsSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (order.evidenceImageUrl != null && order.evidenceTitle != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryContainer.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .border(1.dp, PrimaryGreen.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RemoteImage(
                        url = order.evidenceImageUrl,
                        contentDescription = order.evidenceTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text(
                            order.evidenceTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen
                        )
                        Text(
                            order.evidenceNote ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (showReviewBox) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceContainerLow, RoundedCornerShape(14.dp))
                        .border(1.dp, OutlineVariantSage.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Califica tu pedido", style = MaterialTheme.typography.labelMedium)
                        Row {
                            repeat(5) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = SecondaryTerracotta,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        placeholder = { Text("Escribe un comentario corto (opcional)...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedContainerColor = SurfaceContainerLowest,
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = OutlineVariantSage
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = onReorder,
                        shape = RoundedCornerShape(999.dp),
                        color = BrandOrange,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Volver a pedir",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnBrandOrange,
                            modifier = Modifier.padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    Surface(
                        onClick = onSubmitReview,
                        shape = RoundedCornerShape(999.dp),
                        color = if (order.reviewSubmitted) PrimaryGreen else PrimaryContainer
                    ) {
                        Text(
                            if (order.reviewSubmitted) "Reseña enviada ✓" else "Enviar reseña",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (order.reviewSubmitted) OnPrimaryWhite else PrimaryGreen,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            } else {
                Surface(
                    onClick = onReorder,
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceContainer,
                    border = BorderStroke(1.dp, OutlineVariantSage),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (order.serviceType != ServiceType.ORDER) {
                            Icon(
                                imageVector = Icons.Filled.TwoWheeler,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                        }
                        Text(
                            text = when (order.serviceType) {
                                ServiceType.MOTOTAXI -> "Volver a pedir Moto-taxi"
                                ServiceType.MANDADO -> "Pedir otro mandado"
                                ServiceType.ORDER -> "Volver a pedir"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}
