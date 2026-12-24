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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.DesignAssets
import com.example.model.RiderPanelState
import com.example.ui.components.PillBadge
import com.example.ui.components.RemoteImage
import com.example.ui.components.RiderBottomBar
import com.example.ui.components.RiderTab
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream
import java.util.Locale

@Composable
fun ActiveDeliveryScreen(
    state: RiderPanelState,
    onSelectServiceTab: (Boolean) -> Unit,
    onPhotoCaptured: (String) -> Unit,
    onDeliveryNoteChange: (String) -> Unit,
    onConfirmDelivery: () -> Unit,
    onToggleHelmet: (Boolean) -> Unit,
    onPinChange: (String) -> Unit,
    onVerifyPin: () -> Boolean,
    onCompleteMototaxi: () -> Unit,
    onNavigateTab: (RiderTab) -> Unit,
    onDeliveryPinChange: (String) -> Unit = {},
    onVerifyDeliveryPin: () -> Boolean = { false },
    onUploadEvidenceBytes: ((bytes: ByteArray, mimeType: String, localUri: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val isMototaxi = state.activeServiceIsMototaxi
    var photoMissingError by remember { mutableStateOf(false) }
    var deliveryPinMissingError by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val uploadFn = onUploadEvidenceBytes
            if (uploadFn != null) {
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                val bytes = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
                if (bytes != null && bytes.isNotEmpty()) {
                    uploadFn(bytes, mime, uri.toString())
                } else {
                    onPhotoCaptured(uri.toString())
                }
            } else {
                onPhotoCaptured(uri.toString())
            }
            photoMissingError = false
        }
    }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            RiderBottomBar(
                currentTab = RiderTab.ACTIVA,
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMototaxi) "Viaje activo · ${state.activeMototaxiFolio}" else "Entrega activa · ${state.activeDeliveryOrderNumber}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ganancias hoy: ${String.format(Locale.US, "$%.2f MXN", state.earningsToday)} (${state.servicesToday} servicios)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = PrimaryGreen
                            )
                        }
                        PillBadge(
                            text = if (isMototaxi) "+\$20.00" else "+\$25.00",
                            backgroundColor = PrimaryContainer,
                            contentColor = OnPrimaryContainer
                        )
                    }

                    // Segmented Toggle (debug builds only)
                    if (BuildConfig.DEBUG) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = { onSelectServiceTab(false) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (!isMototaxi) PrimaryGreen else SurfaceContainer,
                                    shadowElevation = if (!isMototaxi) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("rider_tab_delivery")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Envío ${state.activeDeliveryOrderNumber}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (!isMototaxi) FontWeight.Bold else FontWeight.SemiBold
                                            ),
                                            color = if (!isMototaxi) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onSelectServiceTab(true) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isMototaxi) PrimaryGreen else SurfaceContainer,
                                    shadowElevation = if (isMototaxi) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("rider_tab_mototaxi")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Moto-taxi ${state.activeMototaxiFolio}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isMototaxi) FontWeight.Bold else FontWeight.SemiBold
                                            ),
                                            color = if (isMototaxi) OnPrimaryWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Map Preview Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        RemoteImage(
                            url = DesignAssets.MAP_CENTRO_URL,
                            contentDescription = "Ruta en mapa de Acámbaro",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLowest.copy(alpha = 0.95f),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Destino de entrega",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isMototaxi) "Jardín Principal, Centro" else "Calle Allende #214, Centro",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        infoDialog = "Ruta en mapa" to if (isMototaxi) {
                                            "Navegando hacia Jardín Principal, Zona 1 Centro (1.4 km · aprox. 4 min)."
                                        } else {
                                            "Navegando hacia Calle Allende #214, Col. Centro (1.2 km · aprox. 5 min)."
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = PrimaryGreen,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Directions,
                                            contentDescription = null,
                                            tint = OnPrimaryWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Mapa",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OnPrimaryWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!isMototaxi) {
                    // DELIVERY VIEW (#AG-1042)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(PrimaryGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = OnPrimaryWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "1. Recogido en local",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PrimaryGreen
                                    )
                                    Text(
                                        text = "Taquería El Portal · Pedido ${state.activeDeliveryOrderNumber}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "2x Orden de 5 Tacos al Pastor, 1x Agua de Horchata",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.6f))

                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(BrandOrange, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "2",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnBrandOrange
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "2. Entregar a cliente",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SecondaryTerracotta
                                    )
                                    Text(
                                        text = "José Ramírez · Calle Allende #214",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Cobrar en efectivo: \$215.00 MXN (tu envío: \$25.00)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryContainer
                                ) {
                                    IconButton(
                                        onClick = {
                                            infoDialog = "WhatsApp cliente" to "Iniciando chat con José Ramírez sobre la entrega #AG-1042."
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Chat,
                                            contentDescription = "WhatsApp cliente",
                                            tint = OnPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Photo Evidence Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(2.dp, PrimaryGreen.copy(alpha = 0.4f)),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoCamera,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Foto de evidencia de entrega",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                PillBadge(
                                    text = when {
                                        state.deliveryPhotoCaptured -> "Lista ✓"
                                        photoMissingError -> "Falta foto"
                                        else -> "Requerida"
                                    },
                                    backgroundColor = when {
                                        state.deliveryPhotoCaptured -> PrimaryGreen
                                        photoMissingError -> ErrorContainer
                                        else -> SecondaryContainer
                                    },
                                    contentColor = when {
                                        state.deliveryPhotoCaptured -> OnPrimaryWhite
                                        photoMissingError -> OnErrorContainer
                                        else -> OnSecondaryContainer
                                    }
                                )
                            }

                            Text(
                                text = "Toma una foto del pedido entregado en mano o en puerta para respaldar tu entrega.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!state.deliveryPhotoCaptured) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceContainerLow,
                                    border = BorderStroke(1.dp, OutlineVariantSage),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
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
                                                imageVector = Icons.Filled.AddAPhoto,
                                                contentDescription = null,
                                                tint = PrimaryGreen,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                onClick = {
                                                    pickPhotoLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                shape = RoundedCornerShape(999.dp),
                                                color = PrimaryGreen,
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("rider_pick_photo_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PhotoCamera,
                                                        contentDescription = null,
                                                        tint = OnPrimaryWhite,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = "Elegir foto",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = OnPrimaryWhite
                                                    )
                                                }
                                            }
                                            if (BuildConfig.DEBUG) {
                                                Surface(
                                                    onClick = {
                                                        onPhotoCaptured(DesignAssets.FOOD_TACOS_URL)
                                                        photoMissingError = false
                                                    },
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = SurfaceContainerLowest,
                                                    border = BorderStroke(1.dp, OutlineVariantSage),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("rider_simulate_photo_button")
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                                    ) {
                                                        Text(
                                                            text = "Usar foto de prueba",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PrimaryContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        RemoteImage(
                                            url = state.deliveryPhotoUri.ifBlank { DesignAssets.FOOD_TACOS_URL },
                                            contentDescription = "Evidencia de entrega capturada",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Evidencia capturada",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = PrimaryGreen
                                            )
                                            Text(
                                                text = state.deliveryPhotoTimestamp,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "Cambiar foto",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    textDecoration = TextDecoration.Underline
                                                ),
                                                color = PrimaryGreen,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable {
                                                        pickPhotoLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                                    .padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = state.deliveryNote,
                                onValueChange = onDeliveryNoteChange,
                                label = { Text("Nota de entrega (opcional)") },
                                placeholder = { Text("Ej. Entregado en mano a José / Puerta café") },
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
                        }
                    }

                    // Dynamic Delivery PIN Validation Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = PrimaryContainer,
                        border = BorderStroke(
                            1.dp,
                            if (deliveryPinMissingError && !state.deliveryPinVerified) OnErrorContainer else PrimaryGreen.copy(alpha = 0.25f)
                        ),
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
                                Text(
                                    text = "PIN de entrega del cliente",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnPrimaryContainer
                                )
                                PillBadge(
                                    text = when {
                                        state.deliveryPinVerified -> "Verificado ✓"
                                        deliveryPinMissingError -> "Requerido"
                                        else -> "Pendiente"
                                    },
                                    backgroundColor = when {
                                        state.deliveryPinVerified -> PrimaryGreen
                                        deliveryPinMissingError -> ErrorContainer
                                        else -> SecondaryContainer
                                    },
                                    contentColor = when {
                                        state.deliveryPinVerified -> OnPrimaryWhite
                                        deliveryPinMissingError -> OnErrorContainer
                                        else -> OnSecondaryContainer
                                    }
                                )
                            }
                            Text(
                                text = "Solicita al cliente el código de 4 dígitos que aparece en su pantalla de seguimiento.",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnPrimaryContainer
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.deliveryPinInput,
                                    onValueChange = {
                                        onDeliveryPinChange(it)
                                        deliveryPinMissingError = false
                                    },
                                    placeholder = { Text("0000") },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(
                                        letterSpacing = 6.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryGreen,
                                        unfocusedBorderColor = OutlineVariantSage,
                                        focusedContainerColor = SurfaceContainerLowest,
                                        unfocusedContainerColor = SurfaceContainerLowest
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rider_delivery_pin_input")
                                )
                                Surface(
                                    onClick = {
                                        val ok = onVerifyDeliveryPin()
                                        deliveryPinMissingError = !ok
                                        infoDialog = if (ok) {
                                            "PIN verificado" to "El PIN coincide con el pedido ${state.activeDeliveryOrderNumber}."
                                        } else {
                                            "PIN incorrecto" to "Verifica el código de 4 dígitos con el cliente antes de finalizar la entrega."
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = PrimaryGreen,
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("rider_verify_delivery_pin_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                                    ) {
                                        Text(
                                            text = if (state.deliveryPinVerified) "PIN OK ✓" else "Validar PIN",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = OnPrimaryWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Confirm Delivery Button
                    Surface(
                        onClick = {
                            if (!state.deliveryConfirmed) {
                                if (!state.deliveryPhotoCaptured) {
                                    photoMissingError = true
                                } else if (!state.deliveryPinVerified) {
                                    deliveryPinMissingError = true
                                    infoDialog = "Falta validar el PIN" to "Ingresa y valida el PIN de 4 dígitos del cliente antes de confirmar la entrega."
                                } else {
                                    onConfirmDelivery()
                                }
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (state.deliveryConfirmed) PrimaryGreen else BrandOrange,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("rider_confirm_delivery_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = if (state.deliveryConfirmed) {
                                    "Entrega confirmada con evidencia ✓"
                                } else {
                                    "Confirmar entrega con evidencia"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (state.deliveryConfirmed) OnPrimaryWhite else OnBrandOrange
                            )
                        }
                    }
                } else {
                    // MOTO-TAXI VIEW (#MT-2084)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = PrimaryContainer,
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Abordaje seguro",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnPrimaryContainer
                                    )
                                }
                                PillBadge(
                                    text = "1 pasajero",
                                    backgroundColor = PrimaryGreen,
                                    contentColor = OnPrimaryWhite
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceContainerLowest,
                                border = BorderStroke(1.dp, OutlineVariantSage),
                                onClick = { onToggleHelmet(!state.helmetHandedOver) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = state.helmetHandedOver,
                                        onCheckedChange = onToggleHelmet,
                                        colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.SportsMotorsports,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Casco extra entregado al pasajero",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.boardingPinInput,
                                    onValueChange = onPinChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(
                                        letterSpacing = 6.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryGreen,
                                        unfocusedBorderColor = OutlineVariantSage,
                                        focusedContainerColor = SurfaceContainerLowest,
                                        unfocusedContainerColor = SurfaceContainerLowest
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rider_pin_input")
                                )
                                Surface(
                                    onClick = {
                                        val ok = onVerifyPin()
                                        infoDialog = if (ok) {
                                            "PIN verificado" to "El PIN coincide con el viaje ${state.activeMototaxiFolio} de Mariana López."
                                        } else {
                                            "PIN incorrecto" to "Solicita al pasajero el PIN de 4 dígitos que aparece en su pantalla."
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = PrimaryGreen,
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("rider_verify_pin_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                                    ) {
                                        Text(
                                            text = if (state.boardingPinVerified) "PIN OK ✓" else "Validar PIN",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = OnPrimaryWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Passenger Steps Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(PrimaryGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = OnPrimaryWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "1. Pasajero recogido",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PrimaryGreen
                                    )
                                    Text(
                                        text = "Mariana López · Calle Hidalgo #142",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Casco extra entregado · PIN verificado",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryContainer
                                ) {
                                    IconButton(
                                        onClick = {
                                            infoDialog = "WhatsApp pasajero" to "Iniciando chat con Mariana López sobre el viaje #MT-2084."
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Chat,
                                            contentDescription = "WhatsApp pasajero",
                                            tint = OnPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.6f))

                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(BrandOrange, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "2",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnBrandOrange
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "2. Llevar a destino y cobrar",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SecondaryTerracotta
                                    )
                                    Text(
                                        text = "Jardín Principal, Zona 1 Centro",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Cobrar en efectivo: \$30.00 MXN (tu pago: \$20.00)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Complete Ride Button
                    Surface(
                        onClick = {
                            if (!state.mototaxiRideCompleted) {
                                if (!state.boardingPinVerified) {
                                    infoDialog = "PIN requerido" to "Valida el PIN de abordaje del pasajero antes de finalizar el viaje."
                                } else {
                                    onCompleteMototaxi()
                                }
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (state.mototaxiRideCompleted) PrimaryGreen else BrandOrange,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("rider_complete_mototaxi_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = if (state.mototaxiRideCompleted) {
                                    "Viaje completado y sumado a billetera ✓"
                                } else {
                                    "Confirmar viaje completado"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (state.mototaxiRideCompleted) OnPrimaryWhite else OnBrandOrange
                            )
                        }
                    }
                }
            }
        }
    }

    if (infoDialog != null) {
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text(infoDialog?.first ?: "") },
            text = { Text(infoDialog?.second ?: "") },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("Entendido", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
