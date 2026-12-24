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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmergencyShare
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.AcambaroUiState
import com.example.ui.components.AcambaroBottomBar
import com.example.ui.components.CustomerTab
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainerLowest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.DeleteForever
import com.example.util.LegalConfig
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.SurfaceCream

@Composable
fun ProfileScreen(
    uiState: AcambaroUiState,
    onChangeRole: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenGoPlus: () -> Unit,
    onOpenAvailableServices: () -> Unit = {},
    onOpenSystemStates: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onNavigateTab: (CustomerTab) -> Unit
) {
    val context = LocalContext.current
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SurfaceCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AcambaroBottomBar(
                currentTab = CustomerTab.PROFILE,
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
                        .padding(horizontal = 16.dp, vertical = 22.dp),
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
                                .size(56.dp)
                                .background(BrandOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.userName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnBrandOrange
                            )
                        }
                        Column {
                            Text(
                                text = uiState.userFullName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnPrimaryWhite
                            )
                            Text(
                                text = "${uiState.userPhone} · Rol: ${uiState.selectedRole.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryContainer
                            )
                        }
                    }

                    if (BuildConfig.DEBUG) {
                        Surface(
                            onClick = onChangeRole,
                            shape = RoundedCornerShape(999.dp),
                            color = OnPrimaryWhite.copy(alpha = 0.16f),
                            modifier = Modifier.testTag("profile_change_role_button")
                        ) {
                            Text(
                                text = "Cambiar rol",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = OnPrimaryWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Account Settings Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Filled.LocationOn,
                            iconTint = PrimaryGreen,
                            title = "Mis direcciones",
                            subtitle = "${uiState.userAddress} (${uiState.selectedZone.title})",
                            onClick = {
                                infoDialog = "Mis direcciones" to "Dirección principal: ${uiState.userAddressDetail}. Referencia: ${uiState.userAddressRef}."
                            }
                        )
                        HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Filled.Payments,
                            iconTint = PrimaryGreen,
                            title = "Preferencias de pago",
                            subtitle = "Efectivo y SPEI · Tarjeta próximamente",
                            onClick = {
                                infoDialog = "Preferencias de pago" to "Actualmente aceptamos Efectivo al recibir y Transferencia SPEI directa. Pagos con tarjeta estarán disponibles próximamente."
                            }
                        )
                        HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Filled.Notifications, contentDescription = null, tint = PrimaryGreen)
                                Column {
                                    Text("Notificaciones", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Avisos de pedido y Rasca y Gana",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.notificationsEnabled,
                                onCheckedChange = onToggleNotifications,
                                colors = SwitchDefaults.colors(checkedTrackColor = PrimaryGreen)
                            )
                        }
                        HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Filled.EmergencyShare,
                            iconTint = PrimaryGreen,
                            title = "Contacto de confianza",
                            subtitle = uiState.trustedContact,
                            onClick = {
                                infoDialog = "Contacto de confianza" to "Al compartir un viaje en Moto-taxi, enviaremos la ruta y PIN a ${uiState.trustedContact}."
                            }
                        )
                        HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Filled.WorkspacePremium,
                            iconTint = SecondaryTerracotta,
                            title = "Acámbaro Go Plus",
                            subtitle = if (uiState.goPlus.isActive) {
                                if (uiState.goPlus.isFreeDeliveryExhausted) {
                                    "Activa · Envíos gratis agotados (0/${uiState.goPlus.freeDeliveriesTotal})"
                                } else {
                                    "Activa · ${uiState.goPlus.freeDeliveriesRemaining} de ${uiState.goPlus.freeDeliveriesTotal} envíos gratis"
                                }
                            } else {
                                "¡Ya disponible! · Desde \$99 MXN/mes"
                            },
                            subtitleColor = if (uiState.goPlus.isFreeDeliveryExhausted) SecondaryTerracotta else PrimaryGreen,
                            testTag = "profile_go_plus_row",
                            onClick = onOpenGoPlus
                        )
                        HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                        ProfileMenuRow(
                            icon = Icons.Filled.TwoWheeler,
                            iconTint = PrimaryGreen,
                            title = "Servicios activos",
                            subtitle = "Moto-taxi, Go Plus y Premios disponibles",
                            subtitleColor = PrimaryGreen,
                            testTag = "profile_available_services_row",
                            onClick = onOpenAvailableServices
                        )
                        if (BuildConfig.DEBUG) {
                            HorizontalDivider(color = OutlineVariantSage.copy(alpha = 0.5f))
                            ProfileMenuRow(
                                icon = Icons.Filled.Tune,
                                iconTint = PrimaryGreen,
                                title = "Estados de la app",
                                subtitle = "Vista previa: vacío, carga y error",
                                testTag = "profile_system_states_row",
                                onClick = onOpenSystemStates
                            )
                        }
                    }
                }

                // Support Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("¿Necesitas ayuda?", style = MaterialTheme.typography.titleMedium, color = PrimaryGreen)
                            Text("Soporte Lun–Dom 9:00–21:00", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
                        }
                        Surface(
                            onClick = {
                                infoDialog = "Soporte WhatsApp" to "Nuestro equipo local en Acámbaro atiende de lunes a domingo de 9:00 a 21:00 hrs."
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = PrimaryGreen
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = null,
                                    tint = OnPrimaryWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("WhatsApp", style = MaterialTheme.typography.labelMedium, color = OnPrimaryWhite)
                            }
                        }
                    }
                }

                // Legal Links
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
                        Text(
                            "Información legal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LegalRow("Aviso de privacidad") {
                            LegalConfig.openSafeHttpsUrl(context, LegalConfig.privacyPolicyUrl)
                        }
                        LegalRow("Términos y condiciones") {
                            LegalConfig.openSafeHttpsUrl(context, LegalConfig.termsUrl)
                        }
                        LegalRow("Política de cancelaciones") {
                            infoDialog = "Política de cancelaciones" to "Puedes cancelar sin costo antes de que el local confirme la preparación de tu pedido."
                        }
                    }
                }

                // Account Deletion (Google Play Data Safety requirement)
                Surface(
                    onClick = { showDeleteConfirm = true },
                    enabled = !uiState.isDeletingAccount,
                    shape = RoundedCornerShape(20.dp),
                    color = ErrorContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, OnErrorContainer.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = "Eliminar cuenta",
                            tint = OnErrorContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isDeletingAccount) "Eliminando cuenta…" else "Eliminar mi cuenta",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = OnErrorContainer
                            )
                            Text(
                                text = "Borra tus datos personales y cierra sesión de forma permanente.",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnErrorContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("¿Eliminar tu cuenta?") },
            text = {
                Text(
                    "Esta acción es irreversible: se eliminará tu perfil, tus cupones activos y tu acceso en Acámbaro Go. Los registros fiscales de pedidos completados se conservarán de forma anónima."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Eliminar definitivamente", color = OnErrorContainer, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar", color = PrimaryGreen)
                }
            }
        )
    }

    if (infoDialog != null) {
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text(infoDialog?.first ?: "") },
            text = { Text(infoDialog?.second ?: "") },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("Entendido", color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint)
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (subtitleColor == PrimaryGreen) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = subtitleColor
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LegalRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = PrimaryGreen
        )
        Icon(
            imageVector = Icons.Filled.OpenInNew,
            contentDescription = null,
            tint = PrimaryGreen,
            modifier = Modifier.size(18.dp)
        )
    }
}
