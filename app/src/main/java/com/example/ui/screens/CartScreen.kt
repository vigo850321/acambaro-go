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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.AcambaroUiState
import com.example.ui.components.CircularBackButton
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.RemoteImage
import com.example.ui.components.formatMxn
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun CartScreen(
    uiState: AcambaroUiState,
    onBack: () -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onContinueToCheckout: () -> Unit,
    onExploreHome: () -> Unit,
    onRemoveCoupon: () -> Unit = {}
) {
    val biz = uiState.cartBusiness ?: uiState.currentBusiness
    val meetsMin = uiState.cartSubtotal >= biz.minOrder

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
                        Column {
                            Text(
                                text = "Tu carrito",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pedido de un solo local a la vez",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.7f))
                }
            }
        },
        bottomBar = {
            if (uiState.cart.isNotEmpty()) {
                Surface(
                    color = SurfaceContainerLowest,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                        HorizontalDivider(color = OutlineVariantSage)
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            PrimaryOrangeButton(
                                text = "Continuar al pago",
                                trailingText = formatMxn(uiState.cartTotal),
                                testTag = "cart_checkout_button",
                                onClick = onContinueToCheckout
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (uiState.cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(PrimaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text("Tu carrito está vacío", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Agrega platillos de tus locales favoritos en Acámbaro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PrimaryOrangeButton(
                        text = "Explorar locales",
                        onClick = onExploreHome,
                        testTag = "cart_empty_explore_button"
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Business header card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RemoteImage(
                            url = biz.imageUrl,
                            contentDescription = biz.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text(
                                text = biz.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Mismo precio que en el local · 0% comisión",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryGreen
                            )
                        }
                    }
                }

                // Cart items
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
                        uiState.cart.forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${entry.item.shortNote} · ${formatMxn(entry.item.price, false)} c/u",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SurfaceContainer
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    ) {
                                        IconButton(
                                            onClick = { onDecrement(entry.item.id) },
                                            modifier = Modifier.testTag("cart_dec_${entry.item.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .background(SurfaceContainerLowest, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Remove,
                                                    contentDescription = "Quitar uno",
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${entry.quantity}",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { onIncrement(entry.item.id) },
                                            modifier = Modifier.testTag("cart_inc_${entry.item.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .background(PrimaryContainer, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Add,
                                                    contentDescription = "Agregar uno",
                                                    tint = PrimaryGreen,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (idx < uiState.cart.lastIndex) {
                                HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                // Minimum purchase notice
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (meetsMin) PrimaryContainer else SecondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (meetsMin) Icons.Filled.CheckCircle else Icons.Filled.Info,
                            contentDescription = null,
                            tint = if (meetsMin) PrimaryGreen else SecondaryTerracotta,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (meetsMin) {
                                "Cumples con el pedido mínimo del local (${formatMxn(biz.minOrder, false)})."
                            } else {
                                "Te faltan ${formatMxn(biz.minOrder - uiState.cartSubtotal)} para el pedido mínimo."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (meetsMin) PrimaryGreen else SecondaryTerracotta
                        )
                    }
                }

                // Transparent price breakdown
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Resumen de tu pedido",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (uiState.goPlus.isActive) {
                                PillBadge(text = "Go Plus activo")
                            }
                        }

                        if (uiState.goPlus.isActive && uiState.goPlus.isFreeDeliveryExhausted) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SecondaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cart_go_plus_exhausted_banner")
                            ) {
                                Text(
                                    text = "Envíos gratis Go Plus agotados (0/${uiState.goPlus.freeDeliveriesTotal}). Se cobra envío normal hasta ${uiState.goPlus.renewalDate}.",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = SecondaryTerracotta,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        uiState.appliedCoupon?.let { coupon ->
                            val reason = uiState.couponIneligibilityReason
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (reason == null) PrimaryContainer else SecondaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cart_coupon_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (reason == null) {
                                            "Cupón ${coupon.code} aplicado (-${formatMxn(uiState.couponDiscount, false)})"
                                        } else {
                                            reason
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (reason == null) PrimaryGreen else SecondaryTerracotta,
                                        modifier = Modifier.weight(1f)
                                    )
                                    androidx.compose.material3.TextButton(
                                        onClick = onRemoveCoupon,
                                        modifier = Modifier.testTag("cart_remove_coupon_button")
                                    ) {
                                        Text(
                                            text = "Quitar",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (reason == null) PrimaryGreen else SecondaryTerracotta
                                        )
                                    }
                                }
                            }
                        }

                        PriceRow("Subtotal productos", formatMxn(uiState.cartSubtotal))
                        if (uiState.couponSubtotalDiscount > 0.0) {
                            PriceRowWithStrike(
                                label = "Descuento cupón (${uiState.appliedCoupon?.code.orEmpty()})",
                                original = null,
                                finalValue = "-${formatMxn(uiState.couponSubtotalDiscount)}",
                                highlight = true
                            )
                        }
                        PriceRowWithStrike(
                            label = when {
                                uiState.canUseGoPlusFreeDelivery ->
                                    "Envío ${uiState.selectedZone.title} (Go Plus · ${uiState.goPlus.freeDeliveriesRemaining}/${uiState.goPlus.freeDeliveriesTotal} disp.)"
                                uiState.couponShippingDiscount > 0.0 ->
                                    "Envío ${uiState.selectedZone.title} (Cupón ${uiState.appliedCoupon?.code.orEmpty()})"
                                else ->
                                    "Envío ${uiState.selectedZone.title}"
                            },
                            original = if (uiState.deliveryFee < uiState.selectedZone.shippingFee) formatMxn(uiState.selectedZone.shippingFee) else null,
                            finalValue = formatMxn(uiState.deliveryFee),
                            highlight = uiState.deliveryFee < uiState.selectedZone.shippingFee
                        )
                        PriceRowWithStrike(
                            label = if (uiState.goPlus.isActive) "Cuota fija de servicio (Go Plus)" else "Cuota fija de servicio",
                            original = if (uiState.goPlus.isActive) "\$5.00" else null,
                            finalValue = formatMxn(uiState.serviceFee),
                            highlight = uiState.serviceFee == 0.0
                        )

                        HorizontalDivider(color = OutlineVariantSage)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatMxn(uiState.cartTotal),
                                style = MaterialTheme.typography.headlineMedium,
                                color = PrimaryGreen
                            )
                        }

                        Text(
                            text = when {
                                uiState.cartSavings > 0.0 && uiState.couponDiscount > 0.0 ->
                                    "Ahorras ${formatMxn(uiState.cartSavings)} en este pedido · Todos los precios incluyen IVA."
                                uiState.cartSavings > 0.0 ->
                                    "Ahorras ${formatMxn(uiState.cartSavings)} con Acámbaro Go Plus · Todos los precios incluyen IVA."
                                else ->
                                    "Todos los precios incluyen IVA · Sin menús inflados."
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PriceRowWithStrike(
    label: String,
    original: String?,
    finalValue: String,
    highlight: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (original != null) {
                Text(
                    text = original,
                    style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = finalValue,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (highlight) PrimaryGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
