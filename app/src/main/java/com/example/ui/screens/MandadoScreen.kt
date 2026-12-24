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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MandadoState
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.formatMxn
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun MandadoScreen(
    mandado: MandadoState,
    onDescriptionChange: (String) -> Unit,
    onPickupChange: (String) -> Unit,
    onDropoffChange: (String) -> Unit,
    onStopChange: (Int, String) -> Unit,
    onAddStop: () -> Unit,
    onRemoveStop: (Int) -> Unit,
    onConfirmMandado: () -> Unit,
    onNavigateTab: (CustomerTab) -> Unit
) {
    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AcambaroBottomBar(
                currentTab = CustomerTab.MANDADOS,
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Encargar un mandado",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnPrimaryWhite
                        )
                        PillBadge(
                            text = "Desde \$25",
                            backgroundColor = BrandOrange,
                            contentColor = OnBrandOrange
                        )
                    }
                    Text(
                        text = "Recogemos paquetes, llaves, recetas o compras por todo Acámbaro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryContainer
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Free-text description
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
                        Text("¿Qué necesitas que hagamos?", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = mandado.description,
                            onValueChange = onDescriptionChange,
                            placeholder = {
                                Text("Ej. Recoger un sobre en Papelería El Águila y pasar por 2 kg de tortillas en La Esperanza...")
                            },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = OutlineVariantSage
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mandado_description_input")
                        )
                    }
                }

                // Route Points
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
                        Text("Ruta del mandado", style = MaterialTheme.typography.titleMedium)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("1. Punto de recogida", style = MaterialTheme.typography.labelMedium, color = PrimaryGreen)
                            OutlinedTextField(
                                value = mandado.pickupAddress,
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

                        mandado.extraStops.forEachIndexed { idx, stop ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "${idx + 2}. Parada extra (+\$10 MXN)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SecondaryTerracotta
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = stop,
                                        onValueChange = { onStopChange(idx, it) },
                                        placeholder = { Text("Dirección de la parada") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = SurfaceContainerLow,
                                            unfocusedContainerColor = SurfaceContainerLow,
                                            focusedBorderColor = PrimaryGreen,
                                            unfocusedBorderColor = OutlineVariantSage
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ErrorContainer
                                    ) {
                                        IconButton(
                                            onClick = { onRemoveStop(idx) },
                                            modifier = Modifier.testTag("mandado_remove_stop_$idx")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Quitar parada extra",
                                                tint = OnErrorContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${mandado.extraStops.size + 2}. Punto de entrega",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = mandado.dropoffAddress,
                                onValueChange = onDropoffChange,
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

                        Surface(
                            onClick = onAddStop,
                            shape = RoundedCornerShape(999.dp),
                            color = PrimaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mandado_add_stop_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddLocationAlt,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "  Agregar otra parada (+\$10 MXN)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }

                // Price estimate breakdown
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Cotización estimada", style = MaterialTheme.typography.titleMedium)
                            PillBadge(text = "Cotizado antes de confirmar")
                        }
                        QuoteRow("Tarifa base mandado", formatMxn(mandado.baseFee))
                        QuoteRow("Kilómetros extra (1 km × \$5)", formatMxn(mandado.extraKmFee))
                        if (mandado.extraStops.isNotEmpty()) {
                            QuoteRow(
                                "Parada extra (${mandado.extraStops.size} × \$10)",
                                formatMxn(mandado.extraStops.size * mandado.stopFee)
                            )
                        }
                        QuoteRow("Cuota fija de servicio", formatMxn(mandado.serviceFee))
                        HorizontalDivider(color = OutlineVariantSage)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total estimado (IVA inc.)", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                formatMxn(mandado.totalEstimate),
                                style = MaterialTheme.typography.headlineMedium,
                                color = PrimaryGreen
                            )
                        }
                    }
                }

                PrimaryOrangeButton(
                    text = "Confirmar mandado · ${formatMxn(mandado.totalEstimate)}",
                    testTag = "mandado_confirm_button",
                    onClick = onConfirmMandado
                )
            }
        }
    }
}

@Composable
private fun QuoteRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
