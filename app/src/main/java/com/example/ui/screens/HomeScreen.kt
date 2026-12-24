package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DesignAssets
import com.example.model.AcambaroUiState
import com.example.model.Business
import com.example.model.DeliveryZone
import com.example.model.MenuItem
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CustomerTab
import com.example.ui.components.PillBadge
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
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun HomeScreen(
    uiState: AcambaroUiState,
    onSelectZone: (DeliveryZone) -> Unit,
    onOpenCart: () -> Unit,
    onOpenBusiness: (String) -> Unit,
    onOpenMandado: () -> Unit,
    onOpenMototaxi: () -> Unit,
    onNavigateTab: (CustomerTab) -> Unit,
    onRetrySync: () -> Unit = {},
    onDismissError: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf("all") }
    var showZoneDialog by remember { mutableStateOf(false) }

    val filteredBusinesses = remember(uiState.businesses, activeCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        uiState.businesses.filter { biz ->
            val matchCat = activeCategory == "all" || biz.categoryKey == activeCategory
            val matchSearch = q.isEmpty() || biz.searchKeywords.contains(q) || biz.name.lowercase().contains(q)
            matchCat && matchSearch
        }
    }

    val featuredItems = remember(uiState.businesses) {
        uiState.businesses.flatMap { it.menu }.filter { it.featured && it.available }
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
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
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showZoneDialog = true }
                                    .padding(vertical = 4.dp)
                                    .testTag("home_zone_selector"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(BrandOrange, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Zona de entrega",
                                        tint = OnBrandOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Entregar en · ${uiState.selectedZone.title} (${formatMxn(uiState.selectedZone.shippingFee, false)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = uiState.userAddress,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnPrimaryWhite
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.ExpandMore,
                                            contentDescription = "Cambiar zona",
                                            tint = OnPrimaryWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .testTag("home_cart_button")
                            ) {
                                Surface(
                                    onClick = onOpenCart,
                                    shape = CircleShape,
                                    color = OnPrimaryWhite.copy(alpha = 0.16f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.ShoppingCart,
                                            contentDescription = "Ver carrito con ${uiState.cartItemCount} productos",
                                            tint = OnPrimaryWhite,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                if (uiState.cartItemCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 2.dp, y = (-2).dp)
                                            .size(20.dp)
                                            .background(BrandOrange, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${uiState.cartItemCount}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = OnBrandOrange
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "¡Hola, ${uiState.userName}! ¿Qué se te antoja hoy?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnPrimaryWhite
                        )

                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Buscar tacos, pan de Acámbaro, farmacia...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Buscar",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLowest,
                                unfocusedContainerColor = SurfaceContainerLowest,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )
                    }
                }
            }

            if (uiState.isLoadingData || uiState.networkError != null) {
                item {
                    com.example.ui.components.NetworkStatusBanner(
                        isLoading = uiState.isLoadingData,
                        errorMessage = uiState.networkError,
                        onRetry = onRetrySync,
                        onDismiss = onDismissError,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Category Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryChip(
                        label = "Comida",
                        icon = Icons.Filled.Restaurant,
                        selected = activeCategory == "all",
                        iconTint = if (activeCategory == "all") OnPrimaryWhite else PrimaryGreen,
                        onClick = { activeCategory = "all" }
                    )
                    CategoryChip(
                        label = "Antojitos",
                        icon = Icons.Filled.LocalFireDepartment,
                        selected = activeCategory == "antojitos",
                        iconTint = if (activeCategory == "antojitos") OnPrimaryWhite else SecondaryTerracotta,
                        onClick = { activeCategory = "antojitos" }
                    )
                    CategoryChip(
                        label = "Panadería",
                        icon = Icons.Filled.BakeryDining,
                        selected = activeCategory == "panaderia",
                        iconTint = if (activeCategory == "panaderia") OnPrimaryWhite else SecondaryTerracotta,
                        onClick = { activeCategory = "panaderia" }
                    )
                    CategoryChip(
                        label = "Abarrotes",
                        icon = Icons.Filled.Storefront,
                        selected = activeCategory == "abarrotes",
                        iconTint = if (activeCategory == "abarrotes") OnPrimaryWhite else PrimaryGreen,
                        onClick = { activeCategory = "abarrotes" }
                    )
                    CategoryChip(
                        label = "Farmacia",
                        icon = Icons.Filled.Medication,
                        selected = activeCategory == "farmacia",
                        iconTint = if (activeCategory == "farmacia") OnPrimaryWhite else PrimaryGreen,
                        onClick = { activeCategory = "farmacia" }
                    )
                    CategoryChip(
                        label = "Mandados",
                        icon = Icons.Filled.TwoWheeler,
                        selected = false,
                        iconTint = SecondaryTerracotta,
                        onClick = onOpenMandado
                    )
                    Surface(
                        onClick = onOpenMototaxi,
                        shape = RoundedCornerShape(999.dp),
                        color = BrandOrange,
                        contentColor = OnBrandOrange,
                        modifier = Modifier.testTag("home_chip_mototaxi")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsMotorsports,
                                contentDescription = null,
                                tint = OnBrandOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Moto-taxi",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnBrandOrange
                            )
                        }
                    }
                }
            }

            // Promo Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PrimaryGreen,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.banner_acambaro_go),
                            contentDescription = "Llegó Acámbaro Go: lo local a tu puerta, 0% de comisión a locales, envío desde \$25",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Envío desde \$25 MXN",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = OnPrimaryWhite
                                )
                                Text(
                                    text = "Mismo precio que en el local · IVA incluido",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            PillBadge(
                                text = uiState.selectedZone.shortLabel,
                                backgroundColor = BrandOrange,
                                contentColor = OnBrandOrange
                            )
                        }
                    }
                }
            }

            // Moto-taxi Quick Access Card
            item {
                Surface(
                    onClick = onOpenMototaxi,
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.5.dp, PrimaryGreen.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_mototaxi_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.mototaxi_acambaro),
                            contentDescription = "Pedir Moto-taxi Acámbaro",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(104.dp)
                                .height(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Moto-taxi",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                PillBadge(
                                    text = "Activo",
                                    backgroundColor = PrimaryContainer,
                                    contentColor = PrimaryGreen
                                )
                            }
                            Text(
                                text = "Viajes desde \$25 MXN · Casco extra incluido",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(BrandOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Solicitar Moto-taxi",
                                tint = OnBrandOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Boosted Products Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Platillos destacados",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PillBadge(
                            text = "Recomendados",
                            backgroundColor = SecondaryContainer,
                            contentColor = SecondaryTerracotta
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        featuredItems.forEach { dish ->
                            FeaturedDishCard(
                                item = dish,
                                highlightBorder = dish.businessId == "biz_portal",
                                onClick = { onOpenBusiness(dish.businessId) }
                            )
                        }
                    }
                }
            }

            // Locales Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Locales cerca de ti",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    PillBadge(
                        text = "0% comisión a locales",
                        backgroundColor = PrimaryContainer,
                        contentColor = PrimaryGreen
                    )
                }
            }

            // Businesses List or Empty Fallback
            if (filteredBusinesses.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariantSage),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(PrimaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TwoWheeler,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                            }
                            Text(
                                text = "¿No encuentras ese local o tienda?",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Pídelo directo con un Mandado desde \$25 MXN en Zona 1.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                onClick = onOpenMandado,
                                shape = RoundedCornerShape(999.dp),
                                color = BrandOrange,
                                modifier = Modifier.testTag("home_empty_mandado_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Pedir un Mandado",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnBrandOrange
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = OnBrandOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredBusinesses, key = { it.id }) { biz ->
                    BusinessCard(
                        business = biz,
                        onClick = { onOpenBusiness(biz.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    if (showZoneDialog) {
        AlertDialog(
            onDismissRequest = { showZoneDialog = false },
            title = { Text("Selecciona tu zona") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeliveryZone.entries.forEach { zone ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectZone(zone)
                                    showZoneDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = zone == uiState.selectedZone,
                                onClick = {
                                    onSelectZone(zone)
                                    showZoneDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                            )
                            Column {
                                Text(
                                    text = "${zone.title} · ${zone.feeRangeLabel}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = zone.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showZoneDialog = false }) {
                    Text("Listo", color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun CategoryChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    iconTint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) PrimaryGreen else SurfaceContainerLowest,
        border = if (selected) null else BorderStroke(1.dp, OutlineVariantSage)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) OnPrimaryWhite else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FeaturedDishCard(
    item: MenuItem,
    highlightBorder: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlightBorder) BrandOrange.copy(alpha = 0.7f) else OutlineVariantSage
        ),
        shadowElevation = 2.dp,
        modifier = Modifier.width(232.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RemoteImage(
                url = item.imageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                PillBadge(
                    text = "Destacado",
                    backgroundColor = if (highlightBorder) BrandOrange else SecondaryContainer,
                    contentColor = if (highlightBorder) OnBrandOrange else SecondaryTerracotta
                )
                Text(
                    text = item.name.removePrefix("Orden de "),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatMxn(item.price),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryGreen
                )
            }
        }
    }
}

@Composable
private fun BusinessCard(
    business: Business,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = if (business.isBoosted) 2.dp else 1.dp,
            color = if (business.isBoosted) BrandOrange else OutlineVariantSage.copy(alpha = 0.6f)
        ),
        shadowElevation = if (business.isBoosted) 4.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("business_card_${business.id}")
    ) {
        Column {
            Box {
                RemoteImage(
                    url = business.imageUrl,
                    contentDescription = business.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                )
                PillBadge(
                    text = if (business.isPaused) "En pausa · 30 min" else "0% comisión",
                    backgroundColor = if (business.isPaused) SecondaryContainer else PrimaryGreen,
                    contentColor = if (business.isPaused) SecondaryTerracotta else OnPrimaryWhite,
                    icon = Icons.Filled.Verified,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
                if (business.isBoosted) {
                    PillBadge(
                        text = "Destacado",
                        backgroundColor = BrandOrange,
                        contentColor = OnBrandOrange,
                        icon = Icons.Filled.Campaign,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = business.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Calificación",
                            tint = SecondaryTerracotta,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${business.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Text(
                    text = business.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = if (business.id == "biz_lupita") Icons.Filled.SoupKitchen else Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = if (business.id == "biz_lupita") SecondaryTerracotta else PrimaryGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = business.etaLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (business.id == "biz_lupita") SecondaryTerracotta else PrimaryGreen
                    )
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = business.zoneLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
