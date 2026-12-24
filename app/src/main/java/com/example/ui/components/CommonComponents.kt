package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream
import java.util.Locale

fun formatMxn(amount: Double, showDecimals: Boolean = true): String {
    return if (showDecimals) {
        String.format(Locale.US, "$%.2f MXN", amount)
    } else {
        String.format(Locale.US, "$%.0f MXN", amount)
    }
}

enum class CustomerTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    MANDADOS("mandado", "Mandados", Icons.Filled.TwoWheeler, Icons.Outlined.TwoWheeler),
    ORDERS("orders", "Pedidos", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    REWARDS("rewards", "Premios", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    PROFILE("profile", "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AcambaroBottomBar(
    currentTab: CustomerTab,
    onTabSelected: (CustomerTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceContainerLowest,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = OutlineVariantSage, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomerTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val tint = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("nav_tab_${tab.route}")
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

enum class BusinessTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    PEDIDOS("business_dashboard", "Pedidos", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    MENU("business_menu", "Menú", Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu),
    BALANCE("business_balance", "Balance", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
}

@Composable
fun BusinessBottomBar(
    currentTab: BusinessTab,
    onTabSelected: (BusinessTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceContainerLowest,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = OutlineVariantSage, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BusinessTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val tint = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("biz_nav_${tab.route}")
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

enum class RiderTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    OFERTAS("rider_offers", "Ofertas", Icons.Filled.TwoWheeler, Icons.Outlined.TwoWheeler),
    ACTIVA("rider_active", "Activa", Icons.Filled.Navigation, Icons.Outlined.Navigation),
    BILLETERA("rider_wallet", "Billetera", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
}

@Composable
fun RiderBottomBar(
    currentTab: RiderTab,
    onTabSelected: (RiderTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceContainerLowest,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = OutlineVariantSage, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RiderTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val tint = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("rider_nav_${tab.route}")
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BoostPromoDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Campaign,
                contentDescription = null,
                tint = BrandOrange,
                modifier = Modifier.size(28.dp)
            )
        },
        title = { Text("Impulsar tu local") },
        text = {
            Text(
                "Destaca tu negocio y platillos estrella en la portada de Acámbaro Go durante 7 días. Tus clientes siguen pagando el mismo precio de mostrador con 0% comisión."
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendido", color = PrimaryGreen, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun PapelPicadoBanner(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val count = 8
        val gap = 2.dp.toPx()
        val flagWidth = (size.width - gap * (count - 1)) / count
        val h = size.height
        val notchY = h * 0.72f
        for (i in 0 until count) {
            val left = i * (flagWidth + gap)
            val color = if (i % 2 == 0) PrimaryGreen else BrandOrange
            val path = Path().apply {
                moveTo(left, 0f)
                lineTo(left + flagWidth, 0f)
                lineTo(left + flagWidth, notchY)
                lineTo(left + flagWidth / 2f, h)
                lineTo(left, notchY)
                close()
            }
            drawPath(path = path, color = color)
            drawCircle(
                color = SurfaceCream,
                radius = 4.dp.toPx(),
                center = Offset(left + flagWidth / 2f, h * 0.43f)
            )
        }
    }
}

@Composable
fun RemoteImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackColor: Color = PrimaryContainer,
    fallbackIcon: ImageVector = Icons.Filled.Storefront
) {
    val localResId = when (url) {
        "local:logo_acambaro_go" -> R.drawable.logo_acambaro_go
        "local:mototaxi_acambaro" -> R.drawable.mototaxi_acambaro
        "local:banner_acambaro_go" -> R.drawable.banner_acambaro_go
        "local:tacos_pastor" -> R.drawable.img_tacos_pastor_1798074283049
        "local:pan_acambaro" -> R.drawable.img_pan_acambaro_1798074282867
        "local:pozole_fonda" -> R.drawable.img_pozole_fonda_1798074284330
        "local:mapa_centro" -> R.drawable.img_mapa_centro_1798074286027
        "local:avatar_repartidor" -> R.drawable.img_avatar_repartidor_1798074284559
        else -> null
    }
    if (localResId != null) {
        Image(
            painter = painterResource(id = localResId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
        return
    }
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = {
            Box(
                modifier = Modifier
                    .background(fallbackColor)
                    .matchParentSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = PrimaryGreen.copy(alpha = 0.45f),
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .background(fallbackColor)
                    .matchParentSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = PrimaryGreen.copy(alpha = 0.6f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    )
}

@Composable
fun CircularBackButton(
    onClick: () -> Unit,
    contentDescription: String = "Regresar",
    border: BorderStroke? = BorderStroke(1.dp, OutlineVariantSage),
    containerColor: Color = SurfaceContainerLowest,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = border,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun PillBadge(
    text: String,
    backgroundColor: Color = PrimaryContainer,
    contentColor: Color = PrimaryGreen,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PrimaryOrangeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector? = null,
    leadingIcon: ImageVector? = null,
    trailingText: String? = null,
    testTag: String = "cta_orange_button"
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = BrandOrange,
        contentColor = OnBrandOrange,
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (trailingText != null) Arrangement.SpaceBetween else Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = OnBrandOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = OnBrandOrange
                )
                if (trailingIcon != null && trailingText == null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = OnBrandOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = OnBrandOrange
                )
            }
        }
    }
}
