package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesignAssets
import com.example.model.ActiveMototaxiRide
import com.example.ui.components.CircularBackButton
import com.example.ui.components.PillBadge
import com.example.ui.components.RemoteImage
import com.example.ui.components.formatMxn
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.BuildConfig
import com.example.location.GeoPoint
import com.example.ui.components.AcambaroLiveMap
import com.example.ui.theme.SurfaceCream

@Composable
fun MototaxiRideScreen(
    ride: ActiveMototaxiRide,
    onBack: () -> Unit,
    liveRiderLat: Double? = null,
    liveRiderLng: Double? = null
) {
    var dialogMessage by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .windowInsetsPadding(WindowInsets.navigationBars)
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
                        Text(
                            "Viaje en Moto-taxi",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnPrimaryWhite
                        )
                        Text(
                            "Folio ${ride.folio} · ${ride.zoneTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryContainer
                        )
                    }
                }
                PillBadge(
                    text = ride.etaBadge,
                    backgroundColor = BrandOrange,
                    contentColor = OnBrandOrange
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Map
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, OutlineVariantSage),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                ) {
                    val mapsReady = BuildConfig.MAPS_API_KEY.isNotBlank() &&
                        !BuildConfig.MAPS_API_KEY.contains("YOUR_", ignoreCase = true)
                    if (mapsReady) {
                        AcambaroLiveMap(
                            riderPoint = if (liveRiderLat != null && liveRiderLng != null) {
                                GeoPoint(liveRiderLat, liveRiderLng)
                            } else {
                                null
                            },
                            label = "Viaje en Moto-taxi · ${ride.folio}",
                            height = 196.dp
                        )
                    } else {
                        RemoteImage(
                            url = DesignAssets.MAP_CENTRO_URL,
                            contentDescription = "Ubicación en tiempo real del moto-taxi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(46.dp)
                            .background(BrandOrange, CircleShape)
                            .border(2.dp, SurfaceContainerLowest, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TwoWheeler,
                            contentDescription = "Moto-taxi",
                            tint = OnBrandOrange,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceContainerLowest.copy(alpha = 0.95f),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ride.pickup.substringBefore(",")} → ${ride.destination.substringBefore(",")}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = ride.distanceLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            // Security PIN Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PrimaryContainer,
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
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
                            "PIN de seguridad para abordar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen
                        )
                        Text(
                            "Díselo a tu conductor · Casco extra incluido",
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
                            text = ride.pin,
                            style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 3.sp),
                            color = OnPrimaryWhite,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Timeline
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
                    Text("Estado del viaje", style = MaterialTheme.typography.titleMedium)
                    RideStepRow(Icons.Filled.Check, PrimaryGreen, OnPrimaryWhite, "Conductor asignado", "Carlos aceptó tu solicitud", "14:12", MaterialTheme.colorScheme.onSurfaceVariant)
                    RideStepRow(Icons.Filled.TwoWheeler, BrandOrange, OnBrandOrange, "Llegando por ti", "A 2 cuadras de tu punto de partida", "3 min", SecondaryTerracotta, true)
                    RideStepRow(Icons.Filled.Route, SurfaceContainer, MaterialTheme.colorScheme.onSurfaceVariant, "En viaje hacia destino", ride.destination, null, MaterialTheme.colorScheme.onSurfaceVariant)
                    RideStepRow(Icons.Filled.Flag, SurfaceContainer, MaterialTheme.colorScheme.onSurfaceVariant, "Llegaste a tu destino", "Pago en ${ride.paymentLabel.lowercase()} al finalizar", null, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Driver Card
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RemoteImage(
                            url = DesignAssets.AVATAR_CARLOS_URL,
                            contentDescription = "Carlos Mendoza",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(2.dp, PrimaryGreen, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Carlos Mendoza", style = MaterialTheme.typography.titleMedium)
                                PillBadge(text = "4.9", icon = Icons.Filled.Star)
                            }
                            Text(
                                "Moto Italika FT150 · Placas GUA-482-M",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { dialogMessage = "WhatsApp" to "Abriendo chat con Carlos Mendoza (GUA-482-M)." },
                            shape = RoundedCornerShape(999.dp),
                            color = PrimaryGreen,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 13.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Chat, null, tint = OnPrimaryWhite, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("WhatsApp", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = OnPrimaryWhite)
                            }
                        }
                        Surface(
                            onClick = { dialogMessage = "Llamada" to "Conectando con tu conductor verificado Carlos Mendoza." },
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceContainerLow,
                            border = BorderStroke(1.dp, OutlineVariantSage),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 13.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Call, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Llamar", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            dialogMessage = "Compartir viaje" to "Ruta, folio ${ride.folio} y PIN ${ride.pin} compartidos con tu contacto de confianza Ana López."
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = PrimaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Share, null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                "Compartir viaje por WhatsApp",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            // Fare & Support Footer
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
                        Text("Total a pagar (${ride.paymentLabel})", style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatMxn(ride.fareAmount + ride.serviceFee),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen
                        )
                    }
                    Text(
                        "Viaje ${ride.zoneTitle} (${formatMxn(ride.fareAmount, false)}) + Cuota fija de servicio (${formatMxn(ride.serviceFee, false)}) · IVA incluido",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = OutlineVariantSage)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Soporte Lun–Dom 9:00–21:00",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { dialogMessage = "Soporte WhatsApp" to "Atención inmediata para tu viaje ${ride.folio}." }
                        ) {
                            Icon(Icons.Filled.SupportAgent, null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Ayuda WhatsApp", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PrimaryGreen)
                        }
                    }
                }
            }
        }
    }

    if (dialogMessage != null) {
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = { Text(dialogMessage?.first ?: "") },
            text = { Text(dialogMessage?.second ?: "") },
            confirmButton = {
                TextButton(onClick = { dialogMessage = null }) {
                    Text("Entendido", color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun RideStepRow(
    icon: ImageVector,
    bgColor: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailing: String?,
    trailingColor: Color,
    highlightTitle: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (highlightTitle) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (highlightTitle) PrimaryGreen else MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (trailing != null) {
            Text(
                trailing,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (highlightTitle) FontWeight.Bold else FontWeight.Medium
                ),
                color = trailingColor
            )
        }
    }
}
