package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.DesignAssets
import com.example.model.ActiveOrderTracking
import com.example.ui.components.CircularBackButton
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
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
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.location.GeoPoint
import com.example.ui.components.AcambaroLiveMap
import com.example.ui.theme.SurfaceCream

@Composable
fun OrderTrackingScreen(
    tracking: ActiveOrderTracking,
    onBack: () -> Unit,
    onToggleDelivered: (Boolean) -> Unit,
    onSelectStars: (Int) -> Unit,
    onSelectTip: (Int) -> Unit,
    onSubmitRating: () -> Unit,
    onReorder: () -> Unit,
    onOpenSupport: () -> Unit,
    liveRiderLat: Double? = null,
    liveRiderLng: Double? = null
) {
    var whatsappDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = SurfaceContainerLowest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularBackButton(onClick = onBack)
                            Column {
                                Text(
                                    text = "Pedido ${tracking.orderNumber}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = tracking.etaText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                        PillBadge(
                            text = if (tracking.isDelivered) "Entregado" else "En camino",
                            backgroundColor = if (tracking.isDelivered) PrimaryContainer else SecondaryContainer,
                            contentColor = if (tracking.isDelivered) PrimaryGreen else SecondaryTerracotta
                        )
                    }
                    HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.7f))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive State Switcher (debug builds only)
            if (BuildConfig.DEBUG) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceContainerHigh,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            onClick = { onToggleDelivered(false) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (!tracking.isDelivered) PrimaryGreen else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tracking_tab_en_camino")
                        ) {
                            Text(
                                text = "En camino",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (!tracking.isDelivered) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        Surface(
                            onClick = { onToggleDelivered(true) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (tracking.isDelivered) PrimaryGreen else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tracking_tab_entregado")
                        ) {
                            Text(
                                text = "Entregado (Evidencia)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (tracking.isDelivered) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            // Dynamic Delivery PIN Card (shown while order is active)
            if (!tracking.isDelivered && tracking.deliveryPin.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PrimaryContainer,
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tracking_delivery_pin_card")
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
                                "PIN de seguridad de entrega",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                            Text(
                                "Compártelo con el repartidor al recibir tu pedido",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryGreen
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PrimaryGreen,
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = tracking.deliveryPin,
                                style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 3.sp),
                                color = OnPrimaryWhite,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("tracking_delivery_pin_value")
                            )
                        }
                    }
                }
            }

            // Map OR Delivery Evidence Card
            if (!tracking.isDelivered) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.7f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val mapsReady = BuildConfig.MAPS_API_KEY.isNotBlank() &&
                            !BuildConfig.MAPS_API_KEY.contains("YOUR_", ignoreCase = true)
                        if (mapsReady) {
                            AcambaroLiveMap(
                                riderPoint = if (liveRiderLat != null && liveRiderLng != null) {
                                    GeoPoint(liveRiderLat, liveRiderLng)
                                } else {
                                    null
                                },
                                label = "Seguimiento en vivo · ${tracking.orderNumber}",
                                height = 210.dp
                            )
                        } else {
                            RemoteImage(
                                url = DesignAssets.MAP_CENTRO_URL,
                                contentDescription = "Mapa de Acámbaro con ubicación del repartidor",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(BrandOrange, CircleShape)
                                    .border(2.dp, SurfaceContainerLowest, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TwoWheeler,
                                    contentDescription = "Repartidor",
                                    tint = OnBrandOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(4.dp))
                            PillBadge(
                                text = "Carlos · 12 min",
                                backgroundColor = PrimaryGreen,
                                contentColor = OnPrimaryWhite
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(2.dp, PrimaryGreen.copy(alpha = 0.45f)),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                                Text("Evidencia de entrega", style = MaterialTheme.typography.titleMedium)
                            }
                            PillBadge(text = "Evidencia ✓")
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceContainerLow, RoundedCornerShape(16.dp))
                                .border(1.dp, OutlineVariantSage.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RemoteImage(
                                url = tracking.evidenceImageUrl.ifBlank { DesignAssets.FOOD_TACOS_URL },
                                contentDescription = "Foto de entrega",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Entregado en mano · Puerta café",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    "Foto tomada por ${tracking.riderName} hoy a las 19:58",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4-step status timeline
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
                    Text("Estado del pedido", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TimelineStep("Confirmado", Icons.Filled.Check, PrimaryGreen, OnPrimaryWhite, PrimaryGreen, true, Modifier.weight(1f))
                        TimelineStep("Preparando", Icons.Filled.SoupKitchen, PrimaryGreen, OnPrimaryWhite, PrimaryGreen, true, Modifier.weight(1f))
                        TimelineStep(
                            "En camino",
                            Icons.Filled.TwoWheeler,
                            if (tracking.isDelivered) PrimaryGreen else BrandOrange,
                            if (tracking.isDelivered) OnPrimaryWhite else OnBrandOrange,
                            if (tracking.isDelivered) PrimaryGreen else SecondaryTerracotta,
                            true,
                            Modifier.weight(1f)
                        )
                        TimelineStep(
                            "Entregado",
                            Icons.Filled.Home,
                            if (tracking.isDelivered) PrimaryGreen else SurfaceContainerHigh,
                            if (tracking.isDelivered) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            if (tracking.isDelivered) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            tracking.isDelivered,
                            Modifier.weight(1f)
                        )
                    }
                }
            }

            // Rider card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        RemoteImage(
                            url = DesignAssets.AVATAR_CARLOS_URL,
                            contentDescription = tracking.riderName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(2.dp, PrimaryGreen, CircleShape)
                        )
                        Column {
                            Text(tracking.riderName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "★ ${tracking.riderRating} · Placas ${tracking.riderPlate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        onClick = { whatsappDialog = true },
                        shape = RoundedCornerShape(999.dp),
                        color = PrimaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Chat,
                                contentDescription = "WhatsApp",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("WhatsApp", style = MaterialTheme.typography.labelMedium, color = PrimaryGreen)
                        }
                    }
                }
            }

            // Rate & Tip Rider (visible in Entregado state)
            if (tracking.isDelivered) {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Califica tu entrega", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${tracking.selectedStars} / 5",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SecondaryTerracotta
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                val active = star <= tracking.selectedStars
                                IconButton(
                                    onClick = { onSelectStars(star) },
                                    modifier = Modifier.testTag("tracking_star_$star")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                if (active) SecondaryContainer else SurfaceContainerLow,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "$star estrellas",
                                            tint = if (active) SecondaryTerracotta else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Propina para Carlos", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "100% para el repartidor",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryGreen
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0, 10, 20, 30).forEach { tip ->
                                    val active = tip == tracking.selectedTip
                                    Surface(
                                        onClick = { onSelectTip(tip) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) PrimaryGreen else SurfaceContainerLow,
                                        border = if (active) null else BorderStroke(1.dp, OutlineVariantSage),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "\$$tip",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) OnPrimaryWhite else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (tracking.ratingSubmitted) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = PrimaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Calificación enviada ✓",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                )
                            }
                            Text(
                                text = "¡Gracias! Tu calificación y propina fueron enviadas a Carlos.",
                                style = MaterialTheme.typography.labelMedium,
                                color = PrimaryGreen,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            PrimaryOrangeButton(
                                text = if (tracking.selectedTip > 0) {
                                    "Enviar calificación y propina (\$${tracking.selectedTip})"
                                } else {
                                    "Enviar calificación"
                                },
                                testTag = "tracking_submit_rating_button",
                                onClick = onSubmitRating
                            )
                        }
                    }
                }
            }

            // Order Summary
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(tracking.businessName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatMxn(tracking.totalAmount),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen
                        )
                    }
                    Text(
                        tracking.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = onReorder,
                        shape = RoundedCornerShape(999.dp),
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariantSage),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Volver a pedir en ${tracking.businessName}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }

            // Support Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Soporte Lun–Dom 9:00–21:00",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "¿Problema con tu pedido?",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = PrimaryGreen,
                    modifier = Modifier
                        .clickable { onOpenSupport() }
                        .padding(vertical = 8.dp)
                )
            }
        }
    }

    if (whatsappDialog) {
        AlertDialog(
            onDismissRequest = { whatsappDialog = false },
            title = { Text("Contacto con ${tracking.riderName}") },
            text = { Text("Puedes escribir directamente a tu repartidor (${tracking.riderPlate}) vía WhatsApp para coordinar la entrega.") },
            confirmButton = {
                TextButton(onClick = { whatsappDialog = false }) {
                    Text("Entendido", color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun TimelineStep(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    iconColor: Color,
    labelColor: Color,
    bold: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Spacer(modifier: Modifier) = androidx.compose.foundation.layout.Spacer(modifier)
