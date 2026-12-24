package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.DesignAssets
import com.example.model.BusinessOrder
import com.example.model.BusinessOrderStatus
import com.example.model.BusinessPanelState
import com.example.model.KitchenLoad
import com.example.ui.components.BoostPromoDialog
import com.example.ui.components.BusinessBottomBar
import com.example.ui.components.BusinessTab
import com.example.ui.components.PillBadge
import com.example.ui.components.RemoteImage
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream
import java.util.Locale

private enum class DashboardFilter(val label: String) {
    ALL("Todos"),
    RECIBIDO("Recibidos"),
    PREPARANDO("Preparando"),
    REPARTIDOR("Repartidor aquí"),
    EN_CAMINO("Enviados hoy")
}

@Composable
fun BusinessDashboardScreen(
    state: BusinessPanelState,
    onToggleSound: () -> Unit,
    onTogglePause: () -> Unit,
    onSelectKitchenLoad: (KitchenLoad) -> Unit,
    onSelectOrderPrep: (String, Int) -> Unit,
    onRejectOrder: (String) -> Unit,
    onAdvanceOrder: (String) -> Unit,
    onOpenTracking: () -> Unit,
    onSwitchRole: () -> Unit,
    onNavigateTab: (BusinessTab) -> Unit,
    isLoadingData: Boolean = false,
    networkError: String? = null,
    onRetrySync: () -> Unit = {},
    onDismissError: () -> Unit = {}
) {
    var activeFilter by remember { mutableStateOf(DashboardFilter.ALL) }
    var showBoostDialog by remember { mutableStateOf(false) }

    val activeOrders = remember(state.orders, activeFilter) {
        state.orders.filter { order ->
            order.status != BusinessOrderStatus.EN_CAMINO && when (activeFilter) {
                DashboardFilter.ALL -> true
                DashboardFilter.RECIBIDO -> order.status == BusinessOrderStatus.RECIBIDO
                DashboardFilter.PREPARANDO -> order.status == BusinessOrderStatus.PREPARANDO
                DashboardFilter.REPARTIDOR -> order.status == BusinessOrderStatus.REPARTIDOR
                DashboardFilter.EN_CAMINO -> false
            }
        }
    }

    val dispatchedOrders = remember(state.orders) {
        state.orders.filter { it.status == BusinessOrderStatus.EN_CAMINO }
    }

    val counts = remember(state.orders) {
        mapOf(
            DashboardFilter.ALL to state.orders.size,
            DashboardFilter.RECIBIDO to state.orders.count { it.status == BusinessOrderStatus.RECIBIDO },
            DashboardFilter.PREPARANDO to state.orders.count { it.status == BusinessOrderStatus.PREPARANDO },
            DashboardFilter.REPARTIDOR to state.orders.count { it.status == BusinessOrderStatus.REPARTIDOR },
            DashboardFilter.EN_CAMINO to state.orders.count { it.status == BusinessOrderStatus.EN_CAMINO }
        )
    }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BusinessBottomBar(
                currentTab = BusinessTab.PEDIDOS,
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
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PillBadge(
                                text = if (state.isKitchenPaused) {
                                    "0% comisión · En pausa 30 min"
                                } else {
                                    "0% comisión · Cocina activa"
                                },
                                backgroundColor = if (state.isKitchenPaused) ErrorContainer else BrandOrange,
                                contentColor = if (state.isKitchenPaused) OnErrorContainer else OnBrandOrange
                            )
                            Text(
                                text = state.businessName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnPrimaryWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { showBoostDialog = true },
                                shape = RoundedCornerShape(999.dp),
                                color = BrandOrange,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("biz_boost_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Campaign,
                                        contentDescription = null,
                                        tint = OnBrandOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Impulsar",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = OnBrandOrange
                                    )
                                }
                            }
                            if (BuildConfig.DEBUG) {
                                Surface(
                                    onClick = onSwitchRole,
                                    shape = RoundedCornerShape(999.dp),
                                    color = OnPrimaryWhite.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("biz_switch_role_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SwapHoriz,
                                            contentDescription = null,
                                            tint = OnPrimaryWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Rol",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = OnPrimaryWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Sound Alert Bar
                    Surface(
                        color = OnPrimaryWhite.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (state.soundAlertsEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                    contentDescription = null,
                                    tint = BrandOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (state.soundAlertsEnabled) {
                                        "Alertas sonoras de cocina activas"
                                    } else {
                                        "Alertas sonoras silenciadas"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnPrimaryWhite
                                )
                            }
                            Surface(
                                onClick = onToggleSound,
                                shape = RoundedCornerShape(999.dp),
                                color = if (state.soundAlertsEnabled) BrandOrange else SurfaceContainerLowest,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("biz_sound_toggle")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = if (state.soundAlertsEnabled) "Activas" else "Silenciadas",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (state.soundAlertsEnabled) OnBrandOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Kitchen Pause Bar
                    Surface(
                        color = if (state.isKitchenPaused) ErrorContainer else OnPrimaryWhite.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (state.isKitchenPaused) Icons.Filled.PauseCircle else Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = if (state.isKitchenPaused) OnErrorContainer else PrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (state.isKitchenPaused) {
                                        "Pedidos nuevos pausados (30 min)"
                                    } else {
                                        "Recibiendo pedidos · 9:00–22:00"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (state.isKitchenPaused) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (state.isKitchenPaused) OnErrorContainer else OnPrimaryWhite
                                )
                            }
                            Surface(
                                onClick = onTogglePause,
                                shape = RoundedCornerShape(999.dp),
                                color = if (state.isKitchenPaused) OnErrorContainer else SurfaceContainerLowest,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("biz_pause_toggle")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = if (state.isKitchenPaused) "Reanudar" else "Pausar 30 min",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (state.isKitchenPaused) SurfaceContainerLowest else PrimaryGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                com.example.ui.components.NetworkStatusBanner(
                    isLoading = isLoadingData,
                    errorMessage = networkError,
                    onRetry = onRetrySync,
                    onDismiss = onDismissError
                )
                // Kitchen Load Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Restaurant,
                                    contentDescription = null,
                                    tint = SecondaryTerracotta,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Carga de cocina",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Incluye mesas y pedidos presenciales",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            PillBadge(
                                text = state.kitchenLoad.badgeLabel,
                                backgroundColor = if (state.kitchenLoad == KitchenLoad.NORMAL) PrimaryContainer else SecondaryContainer,
                                contentColor = if (state.kitchenLoad == KitchenLoad.NORMAL) OnPrimaryContainer else OnSecondaryContainer
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KitchenLoad.entries.forEach { load ->
                                val selected = state.kitchenLoad == load
                                Surface(
                                    onClick = { onSelectKitchenLoad(load) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) PrimaryGreen else SurfaceContainerLow,
                                    border = if (selected) null else BorderStroke(1.dp, OutlineVariantSage),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("biz_load_${load.name.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = load.chipLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                            ),
                                            color = if (selected) OnPrimaryWhite else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardFilter.entries.forEach { filter ->
                        val isSelected = activeFilter == filter
                        Surface(
                            onClick = { activeFilter = filter },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) PrimaryGreen else SurfaceContainerLowest,
                            border = if (isSelected) null else BorderStroke(1.dp, OutlineVariantSage),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("biz_filter_${filter.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${filter.label} (${counts[filter] ?: 0})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Active Order Cards
                activeOrders.forEach { order ->
                    BusinessOrderCard(
                        order = order,
                        onSelectPrep = { mins -> onSelectOrderPrep(order.id, mins) },
                        onReject = { onRejectOrder(order.id) },
                        onAdvance = { onAdvanceOrder(order.id) }
                    )
                }

                // Dispatched Today Section
                if (activeFilter == DashboardFilter.ALL || activeFilter == DashboardFilter.EN_CAMINO) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Historial de envíos hoy",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                PillBadge(
                                    text = "${dispatchedOrders.size}",
                                    backgroundColor = PrimaryContainer,
                                    contentColor = OnPrimaryContainer
                                )
                            }
                            Text(
                                text = "Ver balance",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = TextDecoration.Underline
                                ),
                                color = PrimaryGreen,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onNavigateTab(BusinessTab.BALANCE) }
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            )
                        }

                        dispatchedOrders.forEach { order ->
                            Surface(
                                onClick = onOpenTracking,
                                shape = RoundedCornerShape(20.dp),
                                color = SurfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (order.timestampLabel == "Salió ahora") PrimaryGreen.copy(alpha = 0.5f)
                                    else OutlineVariantSage.copy(alpha = 0.7f)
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
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val isNow = order.timestampLabel == "Salió ahora"
                                            PillBadge(
                                                text = if (isNow) "En camino" else "Entregado",
                                                backgroundColor = if (isNow) SecondaryContainer else PrimaryContainer,
                                                contentColor = if (isNow) OnSecondaryContainer else OnPrimaryContainer
                                            )
                                            Text(
                                                text = order.timestampLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "Pedido ${order.id} · ${order.customerName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = order.itemsLines.firstOrNull() ?: "Despachado al repartidor",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = String.format(Locale.US, "$%.2f", order.amount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBoostDialog) {
        BoostPromoDialog(onDismiss = { showBoostDialog = false })
    }
}

@Composable
private fun BusinessOrderCard(
    order: BusinessOrder,
    onSelectPrep: (Int) -> Unit,
    onReject: () -> Unit,
    onAdvance: () -> Unit
) {
    val isNew = order.status == BusinessOrderStatus.RECIBIDO
    val isRiderHere = order.status == BusinessOrderStatus.REPARTIDOR

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = when {
            isNew -> BorderStroke(2.dp, BrandOrange)
            isRiderHere -> BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f))
            else -> BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f))
        },
        shadowElevation = if (isNew) 4.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isNew) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(BrandOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = "Nuevo pedido",
                                tint = OnBrandOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (isNew) {
                            Text(
                                text = order.timestampLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SecondaryTerracotta
                            )
                        } else {
                            PillBadge(
                                text = order.timestampLabel,
                                backgroundColor = if (isRiderHere) PrimaryContainer else SecondaryContainer,
                                contentColor = if (isRiderHere) OnPrimaryContainer else OnSecondaryContainer,
                                icon = if (isRiderHere) Icons.Filled.Storefront else Icons.Filled.Restaurant
                            )
                        }
                        Text(
                            text = "Pedido ${order.id} · ${order.customerName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format(Locale.US, "$%.2f", order.amount),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryGreen
                )
            }

            // 4-Step Lifecycle Stepper
            OrderLifecycleStepper(status = order.status)

            // Rider Arrived Banner
            if (isRiderHere) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PrimaryContainer.copy(alpha = 0.65f),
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
                            RemoteImage(
                                url = DesignAssets.AVATAR_CARLOS_URL,
                                contentDescription = order.riderName ?: "Repartidor",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    text = "${order.riderName ?: "Carlos Mendoza"} llegó al local",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Código de entrega: ${order.deliveryCode ?: "Pendiente"}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                        PillBadge(
                            text = "Listo",
                            backgroundColor = SurfaceContainerLowest,
                            contentColor = PrimaryGreen
                        )
                    }
                }
            }

            // Items Box
            if (isNew) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        order.itemsLines.forEach { line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (order.note.isNotBlank()) {
                            Text(
                                text = order.note,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = order.itemsLines.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Prep Time Selector for New Orders
            if (isNew) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tiempo est. en cocina:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 25, 35).forEach { mins ->
                            val active = order.prepMinutes == mins
                            Surface(
                                onClick = { onSelectPrep(mins) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) PrimaryGreen else SurfaceContainerLow,
                                border = if (active) null else BorderStroke(1.dp, OutlineVariantSage),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = "$mins min",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (active) OnPrimaryWhite else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Actions
            when (order.status) {
                BusinessOrderStatus.RECIBIDO -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onReject,
                            shape = RoundedCornerShape(999.dp),
                            color = ErrorContainer,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("biz_reject_${order.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Rechazar",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = OnErrorContainer
                                )
                            }
                        }
                        Surface(
                            onClick = onAdvance,
                            shape = RoundedCornerShape(999.dp),
                            color = PrimaryGreen,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("biz_advance_${order.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Aceptar y preparar (${order.prepMinutes} min)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = OnPrimaryWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                BusinessOrderStatus.PREPARANDO -> {
                    Surface(
                        onClick = onAdvance,
                        shape = RoundedCornerShape(999.dp),
                        color = PrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("biz_advance_${order.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Marcar listo para entrega al repartidor",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = OnPrimaryContainer
                            )
                        }
                    }
                }
                BusinessOrderStatus.REPARTIDOR -> {
                    Surface(
                        onClick = onAdvance,
                        shape = RoundedCornerShape(999.dp),
                        color = PrimaryGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("biz_advance_${order.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Entregar al repartidor (Sale a destino)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnPrimaryWhite
                            )
                        }
                    }
                }
                BusinessOrderStatus.EN_CAMINO -> Unit
            }
        }
    }
}

@Composable
private fun OrderLifecycleStepper(status: BusinessOrderStatus) {
    val activeIdx = when (status) {
        BusinessOrderStatus.RECIBIDO -> 0
        BusinessOrderStatus.PREPARANDO -> 1
        BusinessOrderStatus.REPARTIDOR -> 2
        BusinessOrderStatus.EN_CAMINO -> 3
    }
    val steps: List<Pair<String, ImageVector>> = listOf(
        "Recibido" to Icons.Filled.ReceiptLong,
        "Preparando" to Icons.Filled.Restaurant,
        "En local" to Icons.Filled.Storefront,
        "En camino" to Icons.Filled.TwoWheeler
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        steps.forEachIndexed { idx, (label, icon) ->
            val isCompleted = idx < activeIdx
            val isCurrent = idx == activeIdx
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            color = when {
                                isCompleted -> PrimaryGreen
                                isCurrent -> BrandOrange
                                else -> SurfaceContainerHigh
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.Check else icon,
                        contentDescription = label,
                        tint = when {
                            isCompleted -> OnPrimaryWhite
                            isCurrent -> OnBrandOrange
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCurrent) FontWeight.Bold else if (isCompleted) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = when {
                        isCompleted -> PrimaryGreen
                        isCurrent -> SecondaryTerracotta
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
