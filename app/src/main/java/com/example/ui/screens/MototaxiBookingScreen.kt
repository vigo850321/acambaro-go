package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DesignAssets
import com.example.model.AcambaroUiState
import com.example.model.DeliveryZone
import com.example.model.PaymentMethod
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CircularBackButton
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.RemoteImage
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
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.location.GeoPoint
import com.example.location.LocationTracker
import kotlinx.coroutines.launch
import com.example.ui.theme.SurfaceCream

@Composable
fun MototaxiBookingScreen(
    uiState: AcambaroUiState,
    onBack: () -> Unit,
    onPickupChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onSelectZone: (DeliveryZone) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onRequestRide: () -> Unit,
    onPickupGeoCaptured: (GeoPoint) -> Unit = {},
    onNavigateTab: (CustomerTab) -> Unit
) {
    val selectedZone = uiState.mototaxiZone
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val captureGps: () -> Unit = {
        scope.launch {
            LocationTracker.getCurrentLocation(context)?.let { pt ->
                onPickupGeoCaptured(pt)
                onPickupChange("Mi ubicación GPS (%.4f, %.4f)".format(pt.lat, pt.lng))
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) captureGps()
    }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AcambaroBottomBar(
                currentTab = CustomerTab.HOME,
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
                            Text("Pedir Moto-taxi", style = MaterialTheme.typography.headlineMedium, color = OnPrimaryWhite)
                            Text(
                                "Viajes rápidos por Acámbaro",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryContainer
                            )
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
                // Map preview
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, OutlineVariantSage),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        RemoteImage(
                            url = DesignAssets.MAP_CENTRO_URL,
                            contentDescription = "Mapa de Acámbaro Centro con ruta de moto-taxi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        PillBadge(
                            text = "3 min · 1.4 km",
                            backgroundColor = SurfaceContainerLowest,
                            contentColor = PrimaryGreen,
                            icon = Icons.Filled.TwoWheeler,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                        PillBadge(
                            text = "Casco extra incluido",
                            backgroundColor = PrimaryGreen,
                            contentColor = OnPrimaryWhite,
                            icon = Icons.Filled.SportsMotorsports,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        )
                        Surface(
                            onClick = {
                                if (LocationTracker.hasLocationPermission(context)) {
                                    captureGps()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.4f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = "Usar mi ubicación GPS",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Mi ubicación",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }

                // Route Inputs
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
                        Text("¿A dónde vamos hoy?", style = MaterialTheme.typography.titleMedium)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.MyLocation, null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                                Text("Punto de partida", style = MaterialTheme.typography.labelMedium, color = PrimaryGreen)
                            }
                            OutlinedTextField(
                                value = uiState.mototaxiPickup,
                                onValueChange = onPickupChange,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = OutlineVariantSage
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.LocationOn, null, tint = SecondaryTerracotta, modifier = Modifier.size(18.dp))
                                Text("Destino", style = MaterialTheme.typography.labelMedium, color = SecondaryTerracotta)
                            }
                            OutlinedTextField(
                                value = uiState.mototaxiDestination,
                                onValueChange = onDestinationChange,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = OutlineVariantSage
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Zone Fare Selector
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
                            Text("Tarifa por zona", style = MaterialTheme.typography.titleMedium)
                            Text("1 pasajero", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
                        }

                        DeliveryZone.entries.forEach { zone ->
                            val active = zone == selectedZone
                            val priceBadge = when (zone) {
                                DeliveryZone.ZONE_1 -> "\$25"
                                DeliveryZone.ZONE_2 -> "\$30"
                                DeliveryZone.ZONE_3 -> "\$35–\$40"
                            }
                            Surface(
                                onClick = { onSelectZone(zone) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) PrimaryContainer else SurfaceContainerLow,
                                border = BorderStroke(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) PrimaryGreen else OutlineVariantSage
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mototaxi_zone_${zone.id}")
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
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = active,
                                            onClick = { onSelectZone(zone) },
                                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                                        )
                                        Column {
                                            Text(
                                                zone.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (active) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                zone.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        priceBadge,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Safety banner
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(PrimaryGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.VerifiedUser, null, tint = OnPrimaryWhite, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                "Casco extra incluido y conductor verificado",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                            Text(
                                "Recibirás un PIN de 4 dígitos para confirmar tu abordaje.",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryGreen
                            )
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
                        SimpleRadioRow(
                            title = "Efectivo al abordar",
                            icon = Icons.Filled.Payments,
                            selected = uiState.mototaxiPayment == PaymentMethod.EFECTIVO,
                            onClick = { onSelectPayment(PaymentMethod.EFECTIVO) }
                        )
                        SimpleRadioRow(
                            title = "Transferencia SPEI",
                            icon = Icons.Filled.AccountBalance,
                            selected = uiState.mototaxiPayment == PaymentMethod.SPEI,
                            onClick = { onSelectPayment(PaymentMethod.SPEI) }
                        )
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

                // Fare Summary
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
                                "Viaje Moto-taxi (${selectedZone.title})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(selectedZone.feeRangeLabel, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Cuota fija de servicio",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("\$5.00 MXN", style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = OutlineVariantSage)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total (IVA incluido)", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                selectedZone.motoTaxiTotalLabel,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PrimaryGreen
                            )
                        }
                    }
                }

                PrimaryOrangeButton(
                    text = "Solicitar Moto-taxi · ${selectedZone.motoTaxiTotalLabel}",
                    leadingIcon = Icons.Filled.TwoWheeler,
                    testTag = "mototaxi_request_button",
                    onClick = onRequestRide
                )
            }
        }
    }
}

@Composable
private fun SimpleRadioRow(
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
