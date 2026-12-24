package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DesignAssets
import com.example.model.BusinessMenuProduct
import com.example.model.BusinessPanelState
import com.example.ui.components.BoostPromoDialog
import com.example.ui.components.BusinessBottomBar
import com.example.ui.components.BusinessTab
import com.example.ui.components.RemoteImage
import com.example.ui.components.formatMxn
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

private data class ImageOption(val label: String, val url: String)

@Composable
fun MenuManagerScreen(
    state: BusinessPanelState,
    onToggleAvailability: (String) -> Unit,
    onSaveProduct: (
        editingId: String?,
        name: String,
        price: Double,
        prepTime: String,
        category: String,
        imageUrl: String,
        description: String
    ) -> Unit,
    onNavigateTab: (BusinessTab) -> Unit,
    isUploadingPhoto: Boolean = false,
    onUploadDishPhoto: (bytes: ByteArray, mimeType: String, onUploaded: (String?) -> Unit) -> Unit = { _, _, cb -> cb(null) }
) {
    val prepOptions = remember { listOf("Listo al momento", "10–15 min", "15–25 min", "25–35 min") }
    val categoryOptions = remember { listOf("Tacos y Antojitos", "Comida Corrida", "Panadería", "Abarrotes", "Bebidas") }
    val imageOptions = remember {
        listOf(
            ImageOption("Tacos / Antojitos", DesignAssets.FOOD_TACOS_URL),
            ImageOption("Platillo / Fonda", DesignAssets.FOOD_POZOLE_URL),
            ImageOption("Panadería", DesignAssets.FOOD_PAN_URL),
            ImageOption("Abarrotes / Bebidas", DesignAssets.PROMO_PRICE_URL)
        )
    }

    var formVisible by remember { mutableStateOf(true) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var prodName by remember { mutableStateOf("") }
    var prodPrice by remember { mutableStateOf("") }
    var prodPrep by remember { mutableStateOf("10–15 min") }
    var prodCategory by remember { mutableStateOf("Tacos y Antojitos") }
    var prodImage by remember { mutableStateOf(imageOptions.first()) }
    var uploadedImageUrl by remember { mutableStateOf<String?>(null) }
    var prodDesc by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var showBoostDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dishPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                onUploadDishPhoto(bytes, mime) { url ->
                    if (!url.isNullOrBlank()) {
                        uploadedImageUrl = url
                    }
                }
            } else {
                formError = "No se pudo leer la imagen seleccionada."
            }
        }
    }

    val resetForm = {
        editingId = null
        prodName = ""
        prodPrice = ""
        prodPrep = "10–15 min"
        prodCategory = "Tacos y Antojitos"
        prodImage = imageOptions.first()
        uploadedImageUrl = null
        prodDesc = ""
        formError = null
    }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BusinessBottomBar(
                currentTab = BusinessTab.MENU,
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
                color = SurfaceContainerLowest,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gestor de menú",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Mismo precio que en el mostrador · 0% comisión",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = {
                            resetForm()
                            formVisible = true
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = BrandOrange,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("menu_add_product_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = OnBrandOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Producto",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnBrandOrange
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Add/Edit Product Form
                if (formVisible) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(2.dp, PrimaryGreen.copy(alpha = 0.4f)),
                        shadowElevation = 3.dp,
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
                                Column {
                                    Text(
                                        text = if (editingId != null) "Editar producto" else "Dar de alta producto",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Recibes el 100% del precio que registres",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = SurfaceContainer
                                ) {
                                    IconButton(onClick = { formVisible = false }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Cerrar formulario",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = prodName,
                                onValueChange = {
                                    prodName = it
                                    formError = null
                                },
                                label = { Text("Nombre del producto") },
                                placeholder = { Text("Ej. Orden de 3 Quesadillas de Pastor") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = OutlineVariantSage,
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("menu_prod_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = prodPrice,
                                    onValueChange = {
                                        prodPrice = it.filter { ch -> ch.isDigit() || ch == '.' }
                                        formError = null
                                    },
                                    label = { Text("Precio (\$ MXN)") },
                                    placeholder = { Text("75") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryGreen,
                                        unfocusedBorderColor = OutlineVariantSage,
                                        focusedContainerColor = SurfaceContainerLow,
                                        unfocusedContainerColor = SurfaceContainerLow
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("menu_prod_price_input")
                                )
                                CompactDropdownField(
                                    label = "Prep. estimada",
                                    selectedText = prodPrep,
                                    options = prepOptions,
                                    onSelected = { prodPrep = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CompactDropdownField(
                                    label = "Categoría",
                                    selectedText = prodCategory,
                                    options = categoryOptions,
                                    onSelected = { prodCategory = it },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactDropdownField(
                                    label = "Foto del catálogo",
                                    selectedText = if (uploadedImageUrl != null) "Foto subida ✓" else prodImage.label,
                                    options = imageOptions.map { it.label },
                                    onSelected = { label ->
                                        uploadedImageUrl = null
                                        prodImage = imageOptions.firstOrNull { it.label == label } ?: imageOptions.first()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Surface(
                                onClick = {
                                    dishPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isUploadingPhoto,
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariantSage),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("menu_upload_photo_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isUploadingPhoto) {
                                        CircularProgressIndicator(
                                            color = PrimaryGreen,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoCamera,
                                            contentDescription = "Subir foto del platillo",
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = when {
                                            isUploadingPhoto -> "Subiendo foto a Supabase…"
                                            uploadedImageUrl != null -> "Foto real subida ✓ (toca para cambiar)"
                                            else -> "Subir foto real del platillo (galería)"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = PrimaryGreen
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = prodDesc,
                                onValueChange = { prodDesc = it },
                                label = { Text("Descripción breve") },
                                placeholder = { Text("Ej. Con cebolla, cilantro, piña y salsa a elegir") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = OutlineVariantSage,
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (formError != null) {
                                Text(
                                    text = formError ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Surface(
                                onClick = {
                                    val trimmed = prodName.trim()
                                    val parsedPrice = prodPrice.toDoubleOrNull()
                                    if (trimmed.isEmpty() || parsedPrice == null || parsedPrice <= 0.0) {
                                        formError = "Ingresa un nombre y precio válidos."
                                    } else {
                                        onSaveProduct(
                                            editingId,
                                            trimmed,
                                            parsedPrice,
                                            prodPrep,
                                            prodCategory,
                                            uploadedImageUrl ?: prodImage.url,
                                            prodDesc.trim()
                                        )
                                        resetForm()
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = PrimaryGreen,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("menu_save_product_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Text(
                                        text = if (editingId != null) "Guardar cambios" else "Guardar producto en menú",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = OnPrimaryWhite
                                    )
                                }
                            }
                        }
                    }
                }

                // Count Header & Highlight Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Productos registrados (${state.menuProducts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        onClick = { showBoostDialog = true },
                        shape = RoundedCornerShape(999.dp),
                        color = SecondaryContainer,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("menu_highlight_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = OnSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Destacar",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = OnSecondaryContainer
                            )
                        }
                    }
                }

                // Product List
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.menuProducts.forEach { product ->
                        MenuProductCard(
                            product = product,
                            onToggleAvailable = { onToggleAvailability(product.id) },
                            onEdit = {
                                editingId = product.id
                                prodName = product.name
                                prodPrice = product.price.toInt().toString()
                                prodPrep = product.prepTime
                                prodCategory = product.category
                                prodImage = imageOptions.firstOrNull { it.url == product.imageUrl } ?: imageOptions.first()
                                prodDesc = product.description
                                formError = null
                                formVisible = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showBoostDialog) {
        BoostPromoDialog(onDismiss = { showBoostDialog = false })
    }
}

@Composable
private fun MenuProductCard(
    product: BusinessMenuProduct,
    onToggleAvailable: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (product.available) SurfaceContainerLowest else SurfaceContainerLow,
        border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
        shadowElevation = if (product.available) 1.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RemoteImage(
                url = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .alpha(if (product.available) 1f else 0.45f)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${product.category} · ${product.prepTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatMxn(product.price),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (product.available) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (product.available) "Disponible" else "Agotado",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (product.available) PrimaryGreen else SecondaryTerracotta
                )
                Switch(
                    checked = product.available,
                    onCheckedChange = { onToggleAvailable() },
                    colors = SwitchDefaults.colors(checkedTrackColor = PrimaryGreen)
                )
                Text(
                    text = "Editar",
                    style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onEdit() }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactDropdownField(
    label: String,
    selectedText: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(14.dp),
                color = SurfaceContainerLow,
                border = BorderStroke(1.dp, OutlineVariantSage),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
