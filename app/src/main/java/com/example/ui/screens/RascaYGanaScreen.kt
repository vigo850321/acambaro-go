package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.CouponItem
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun RascaYGanaScreen(
    points: Int,
    scratchRevealed: Boolean,
    coupons: List<CouponItem>,
    onRevealPrize: () -> Unit,
    onUseCoupon: (String) -> Unit,
    onNavigateTab: (CustomerTab) -> Unit
) {
    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AcambaroBottomBar(
                currentTab = CustomerTab.REWARDS,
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
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Rasca y Gana", style = MaterialTheme.typography.headlineMedium, color = OnPrimaryWhite)
                        Text(
                            "Gana cupones en cada pedido local",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryContainer
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = "Puntos",
                                tint = SecondaryTerracotta,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "$points pts",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Scratch Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PillBadge(
                            text = if (scratchRevealed) "Premio desbloqueado (+50 pts)" else "1 tarjeta disponible hoy",
                            backgroundColor = if (scratchRevealed) PrimaryContainer else SecondaryContainer,
                            contentColor = if (scratchRevealed) PrimaryGreen else SecondaryTerracotta
                        )

                        AnimatedContent(
                            targetState = scratchRevealed,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "scratch_card"
                        ) { revealed ->
                            if (!revealed) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = BrandOrange,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CardGiftcard,
                                            contentDescription = null,
                                            tint = OnBrandOrange,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Text(
                                            text = "¡Toca para rascar tu premio!",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = OnBrandOrange,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Puedes ganar envíos gratis o descuentos directos en locales.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnBrandOrange,
                                            textAlign = TextAlign.Center
                                        )
                                        Surface(
                                            onClick = onRevealPrize,
                                            shape = RoundedCornerShape(999.dp),
                                            color = PrimaryGreen,
                                            modifier = Modifier.testTag("scratch_reveal_button")
                                        ) {
                                            Text(
                                                text = "Rascar ahora",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = OnPrimaryWhite,
                                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = PrimaryContainer,
                                    border = BorderStroke(2.dp, PrimaryGreen),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Celebration,
                                            contentDescription = null,
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(42.dp)
                                        )
                                        Text(
                                            text = "¡Ganaste \$25 MXN de envío!",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = PrimaryGreen,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Válido en Zona 1 Centro · Código: ACAMBARO25",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // My Coupons Wallet
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Mi cartera de cupones", style = MaterialTheme.typography.titleLarge)

                    coupons.forEach { coupon ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.7f)),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(
                                                if (coupon.isBakery) PrimaryContainer else SecondaryContainer,
                                                RoundedCornerShape(16.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (coupon.isBakery) Icons.Filled.BakeryDining else Icons.Filled.LocalShipping,
                                            contentDescription = null,
                                            tint = if (coupon.isBakery) PrimaryGreen else SecondaryTerracotta,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column {
                                        Text(coupon.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            coupon.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { if (!coupon.used) onUseCoupon(coupon.id) },
                                    enabled = !coupon.used,
                                    shape = RoundedCornerShape(999.dp),
                                    color = when {
                                        coupon.used -> com.example.ui.theme.SurfaceContainerHigh
                                        coupon.applied -> PrimaryContainer
                                        else -> PrimaryGreen
                                    },
                                    modifier = Modifier.testTag("coupon_use_${coupon.id}")
                                ) {
                                    Text(
                                        text = when {
                                            coupon.used -> "Usado"
                                            coupon.applied -> "Aplicado"
                                            else -> "Usar"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            coupon.used -> MaterialTheme.colorScheme.onSurfaceVariant
                                            coupon.applied -> PrimaryGreen
                                            else -> OnPrimaryWhite
                                        },
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
