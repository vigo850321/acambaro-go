package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DesignAssets
import com.example.model.UserRole
import com.example.ui.components.PillBadge
import com.example.ui.components.RemoteImage
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.OnBrandOrange
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

@Composable
fun RoleSelectorScreen(
    userName: String,
    selectedRole: UserRole,
    onSelectRole: (UserRole) -> Unit,
    onEnterRole: (UserRole) -> Unit
) {
    var supportDialogOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_acambaro_go),
                            contentDescription = "Acámbaro Go",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Hola, $userName",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "¿Cómo entras hoy?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                PillBadge(text = "Acámbaro")
            }

            Text(
                text = "Puedes cambiar de perfil en cualquier momento desde tu cuenta.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Role Cards
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 24.dp)
        ) {
            RoleCard(
                title = "Cliente",
                badge = "Principal",
                description = "Pide comida al mismo precio que en el local o encarga mandados.",
                icon = Icons.Filled.ShoppingBag,
                iconBg = PrimaryGreen,
                iconTint = OnPrimaryWhite,
                isPrimary = selectedRole == UserRole.CLIENTE,
                testTag = "role_card_cliente",
                onClick = {
                    onSelectRole(UserRole.CLIENTE)
                    onEnterRole(UserRole.CLIENTE)
                }
            )
            RoleCard(
                title = "Local / Negocio",
                badge = "0% comisión",
                description = "Recibe pedidos, administra tu menú y cobra el 100% de tus ventas.",
                icon = Icons.Filled.Storefront,
                iconBg = SecondaryContainer,
                iconTint = SecondaryTerracotta,
                isPrimary = selectedRole == UserRole.LOCAL,
                testTag = "role_card_local",
                onClick = {
                    onSelectRole(UserRole.LOCAL)
                    onEnterRole(UserRole.LOCAL)
                }
            )
            RoleCard(
                title = "Repartidor",
                badge = null,
                description = "Conéctate, acepta envíos por zona (\$18–\$32 MXN) y revisa tu billetera.",
                icon = Icons.Filled.TwoWheeler,
                iconBg = BrandOrange,
                iconTint = OnBrandOrange,
                isPrimary = selectedRole == UserRole.REPARTIDOR,
                testTag = "role_card_repartidor",
                onClick = {
                    onSelectRole(UserRole.REPARTIDOR)
                    onEnterRole(UserRole.REPARTIDOR)
                }
            )
        }

        // Support Footer
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SurfaceContainerLow,
            border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.7f)),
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
                    Text(
                        text = "¿Necesitas ayuda?",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Lun–Dom 9:00–21:00",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    onClick = { supportDialogOpen = true },
                    shape = RoundedCornerShape(999.dp),
                    color = PrimaryContainer,
                    modifier = Modifier.testTag("role_support_whatsapp")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryGreen
                        )
                    }
                }
            }
        }
    }

    if (supportDialogOpen) {
        AlertDialog(
            onDismissRequest = { supportDialogOpen = false },
            title = { Text("Soporte Acámbaro Go") },
            text = { Text("Atención directa por WhatsApp de lunes a domingo de 9:00 a 21:00 hrs en Acámbaro, Guanajuato.") },
            confirmButton = {
                TextButton(onClick = { supportDialogOpen = false }) {
                    Text("Cerrar", color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    badge: String?,
    description: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    isPrimary: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = if (isPrimary) 2.dp else 1.dp,
            color = if (isPrimary) PrimaryGreen else OutlineVariantSage
        ),
        shadowElevation = if (isPrimary) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(iconBg, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (badge != null) {
                        PillBadge(
                            text = badge,
                            backgroundColor = PrimaryContainer,
                            contentColor = PrimaryGreen
                        )
                    }
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = if (isPrimary) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
