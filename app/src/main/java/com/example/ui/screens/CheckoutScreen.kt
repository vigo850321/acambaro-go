package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AcambaroUiState
import com.example.model.DeliveryZone
import com.example.model.PaymentMethod
import com.example.ui.components.CircularBackButton
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.formatMxn
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    uiState: AcambaroUiState,
    onBack: () -> Unit,
    onSelectZone: (DeliveryZone) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onOrderNotesChange: (String) -> Unit,
    onConfirmOrder: () -> Unit
) {
    var zoneExpanded by remember { mutableStateOf(false) }
    val biz = uiState.cartBusiness ?: uiState.currentBusiness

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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularBackButton(onClick = onBack)
                        Text(
                            text = "Confirmar pedido",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.7f))
                }
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceContainerLowest,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                    HorizontalDivider(color = OutlineVariantSage)
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        PrimaryOrangeButton(
                            text = "Confirmar pedido",
                            trailingText = formatMxn(uiState.cartTotal),
                            testTag = "checkout_confirm_button",
                            onClick = onConfirmOrder
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Address & Zone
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
                        Text("Dirección y colonia", style = MaterialTheme.typography.titleMedium)
                        PillBadge(text = uiState.selectedZone.title)
                    }

                    Text(
                        text = "Colonia / Zona de envío",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ExposedDropdownMenuBox(
                        expanded = zoneExpanded,
                        onExpandedChange = { zoneExpanded = !zoneExpanded }
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedZone.dropdownLabel,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = zoneExpanded) },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = OutlineVariantSage
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("checkout_zone_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = zoneExpanded,
                            onDismissRequest = { zoneExpanded = false }
                        ) {
                            DeliveryZone.entries.forEach { zone ->
                                DropdownMenuItem(
                                    text = { Text(zone.dropdownLabel) },
                                    onClick = {
                                        onSelectZone(zone)
                                        zoneExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceContainerLow, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(uiState.userAddressDetail, style = MaterialTheme.typography.labelLarge)
                            Text(
                                uiState.userAddressRef,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Estimated Time Breakdown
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SoupKitchen,
                                contentDescription = null,
                                tint = SecondaryTerracotta,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Tiempo estimado", style = MaterialTheme.typography.titleMedium)
                        }
                        PillBadge(
                            text = uiState.selectedZone.totalTime,
                            backgroundColor = SecondaryContainer,
                            contentColor = SecondaryTerracotta
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Preparación en cocina (incl. pedidos en local)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text("15–20 min", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            uiState.selectedZone.transitLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            uiState.selectedZone.transitTime,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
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

                    PaymentMethodOption(
                        title = PaymentMethod.EFECTIVO.title,
                        subtitle = PaymentMethod.EFECTIVO.subtitle,
                        icon = Icons.Filled.Payments,
                        selected = uiState.selectedPayment == PaymentMethod.EFECTIVO,
                        onClick = { onSelectPayment(PaymentMethod.EFECTIVO) }
                    )
                    PaymentMethodOption(
                        title = PaymentMethod.SPEI.title,
                        subtitle = PaymentMethod.SPEI.subtitle,
                        icon = Icons.Filled.AccountBalance,
                        selected = uiState.selectedPayment == PaymentMethod.SPEI,
                        onClick = { onSelectPayment(PaymentMethod.SPEI) }
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceContainer,
                        border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CreditCard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text(
                                        "Tarjeta: próximamente",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "Disponible muy pronto en Acámbaro Go",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            PillBadge(
                                text = "Pronto",
                                backgroundColor = SecondaryContainer,
                                contentColor = SecondaryTerracotta
                            )
                        }
                    }
                }
            }

            // Order Notes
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
                    Text("Notas para el local o repartidor", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = uiState.orderNotes,
                        onValueChange = onOrderNotesChange,
                        placeholder = { Text("Ej. Salsa aparte, tocar el timbre dos veces...") },
                        minLines = 2,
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

            // Totals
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
                    if (uiState.goPlus.isFreeDeliveryExhausted) {
                        Text(
                            "Envíos gratis Go Plus agotados (0/${uiState.goPlus.freeDeliveriesTotal}) · Se cobra envío normal hasta ${uiState.goPlus.renewalDate}.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SecondaryTerracotta
                        )
                    }
                    if (uiState.cartSavings > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiState.couponDiscount > 0.0 && uiState.goPlusSavings > 0.0) {
                                    "Beneficios Go Plus y cupón aplicados"
                                } else if (uiState.couponDiscount > 0.0) {
                                    "Cupón ${uiState.appliedCoupon?.code.orEmpty()} aplicado"
                                } else {
                                    "Beneficio Acámbaro Go Plus aplicado"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                            PillBadge(text = "-${formatMxn(uiState.cartSavings, false)}")
                        }
                    }
                    uiState.couponIneligibilityReason?.let { reason ->
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryTerracotta
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Productos (${biz.name})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(formatMxn(uiState.cartSubtotal), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (uiState.couponSubtotalDiscount > 0.0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Descuento cupón (${uiState.appliedCoupon?.code.orEmpty()})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryGreen
                            )
                            Text(
                                "-${formatMxn(uiState.couponSubtotalDiscount)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Envío ${uiState.selectedZone.title}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatMxn(uiState.deliveryFee),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (uiState.deliveryFee < uiState.selectedZone.shippingFee) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (uiState.deliveryFee < uiState.selectedZone.shippingFee) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Cuota fija de servicio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatMxn(uiState.serviceFee),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (uiState.serviceFee == 0.0) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (uiState.serviceFee == 0.0) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider(color = OutlineVariantSage)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total (IVA incluido)", style = MaterialTheme.typography.headlineMedium)
                        Text(formatMxn(uiState.cartTotal), style = MaterialTheme.typography.headlineMedium, color = PrimaryGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodOption(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) PrimaryContainer.copy(alpha = 0.45f) else SurfaceContainerLow,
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryGreen)
                Column {
                    Text(title, style = MaterialTheme.typography.labelLarge)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
            )
        }
    }
}
