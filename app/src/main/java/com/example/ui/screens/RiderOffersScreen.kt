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
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.RiderOffer
import com.example.model.RiderOfferType
import com.example.model.RiderPanelState
import com.example.ui.components.PillBadge
import com.example.ui.components.RiderBottomBar
import com.example.ui.components.RiderTab
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OutlineSage
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLowest
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.location.LocationTracker
import com.example.ui.theme.SurfaceCream

@Composable
fun RiderOffersScreen(
    state: RiderPanelState,
    onToggleOnline: (Boolean) -> Unit,
    onAcceptOffer: (RiderOfferType) -> Unit,
    onSwitchRole: () -> Unit,
    onNavigateTab: (RiderTab) -> Unit,
    isLoadingData: Boolean = false,
    networkError: String? = null,
    onRetrySync: () -> Unit = {},
    onDismissError: () -> Unit = {},
    onAcceptOfferItem: ((RiderOffer) -> Unit)? = null
) {
    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            RiderBottomBar(
                currentTab = RiderTab.OFERTAS,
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
                        Column {
                            Text(
                                text = "Repartidor · Moto ${state.vehiclePlate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryContainer
                            )
                            Text(
                                text = "Hola, ${state.riderName}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnPrimaryWhite
                            )
                        }
                        if (BuildConfig.DEBUG) {
                            Surface(
                                onClick = onSwitchRole,
                                shape = RoundedCornerShape(999.dp),
                                color = OnPrimaryWhite.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("rider_switch_role_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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

                    // Online / Offline Toggle Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(
                                            color = if (state.isOnline) PrimaryGreen else OutlineSage,
                                            shape = CircleShape
                                        )
                                )
                                Text(
                                    text = if (state.isOnline) {
                                        "Conectado · Recibiendo ofertas"
                                    } else {
                                        "Desconectado · Sin recibir ofertas"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            val context = LocalContext.current
                            val locationLauncher = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.RequestMultiplePermissions()
                            ) { _ ->
                                onToggleOnline(true)
                            }
                            Switch(
                                checked = state.isOnline,
                                onCheckedChange = { enable ->
                                    if (enable && !LocationTracker.hasLocationPermission(context)) {
                                        locationLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    } else {
                                        onToggleOnline(enable)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = PrimaryGreen),
                                modifier = Modifier.testTag("rider_online_switch")
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                com.example.ui.components.NetworkStatusBanner(
                    isLoading = isLoadingData,
                    errorMessage = networkError,
                    onRetry = onRetrySync,
                    onDismiss = onDismissError
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ofertas disponibles",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pago por zona",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!state.isOnline) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariantSage),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Estás desconectado",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Activa el interruptor superior para recibir viajes de Moto-taxi y entregas locales.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    state.offers.forEach { offer ->
                        RiderOfferCard(
                            offer = offer,
                            onAccept = {
                                if (onAcceptOfferItem != null) {
                                    onAcceptOfferItem(offer)
                                } else {
                                    onAcceptOffer(offer.type)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RiderOfferCard(
    offer: RiderOffer,
    onAccept: () -> Unit
) {
    val isMototaxi = offer.type == RiderOfferType.MOTOTAXI
    val isZona2 = offer.badgeLabel.contains("Zona 2")
    val isZona3 = offer.badgeLabel.contains("Zona 3")

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = when {
            offer.isHighlighted && offer.highlightGreen -> BorderStroke(2.dp, PrimaryGreen)
            offer.isHighlighted -> BorderStroke(2.dp, BrandOrange)
            else -> BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f))
        },
        shadowElevation = if (offer.isHighlighted) 4.dp else 1.dp,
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
                PillBadge(
                    text = offer.badgeLabel,
                    backgroundColor = when {
                        isMototaxi -> BrandOrange
                        isZona2 -> SecondaryContainer
                        isZona3 -> SurfaceContainerHigh
                        else -> PrimaryContainer
                    },
                    contentColor = when {
                        isMototaxi -> OnBrandOrange
                        isZona2 -> OnSecondaryContainer
                        isZona3 -> MaterialTheme.colorScheme.onSurface
                        else -> OnPrimaryContainer
                    },
                    icon = if (isMototaxi) Icons.Filled.SportsMotorsports else null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = offer.payoutLabel,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryGreen
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = offer.routeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = offer.detailSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                onClick = onAccept,
                shape = RoundedCornerShape(999.dp),
                color = if (offer.isHighlighted) BrandOrange else PrimaryGreen,
                shadowElevation = if (offer.isHighlighted) 2.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("rider_accept_${offer.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = offer.ctaLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (offer.isHighlighted) OnBrandOrange else OnPrimaryWhite
                    )
                }
            }
        }
    }
}
