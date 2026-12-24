package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DesignAssets
import com.example.ui.components.PapelPicadoBanner
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.components.RemoteImage
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryTerracotta
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream

private data class OnboardingSlide(
    val title: String,
    val body: String,
    val badgeText: String,
    val badgeIsOrange: Boolean,
    val imageUrl: String,
    val localResId: Int? = null,
    val isLogoCard: Boolean = false
)

@Composable
fun SplashOnboardingScreen(
    onFinished: () -> Unit
) {
    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "Lo local, a tu puerta",
                body = "Pide de tus taquerías, fondas, panaderías y tienditas favoritas, o encarga cualquier mandado por todo Acámbaro.",
                badgeText = "Acámbaro, Guanajuato",
                badgeIsOrange = false,
                imageUrl = DesignAssets.ONBOARDING_STREET_URL,
                localResId = R.drawable.banner_acambaro_go
            ),
            OnboardingSlide(
                title = "Moto-taxi y entregas rápidas",
                body = "Pide tu viaje seguro con casco extra incluido o recibe tus compras al mismo precio que en el mostrador, con envío desde \$25 MXN.",
                badgeText = "Moto-taxi ¡Ya disponible!",
                badgeIsOrange = true,
                imageUrl = DesignAssets.PROMO_PRICE_URL,
                localResId = R.drawable.mototaxi_acambaro
            ),
            OnboardingSlide(
                title = "0% de comisión a locales",
                body = "Cada local recibe el 100% de sus ventas. Cuando pides en Acámbaro Go, apoyas directo a las familias de tu ciudad.",
                badgeText = "0% de comisión a locales",
                badgeIsOrange = false,
                imageUrl = DesignAssets.LOGO_URL,
                localResId = R.drawable.logo_acambaro_go,
                isLogoCard = true
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PapelPicadoBanner()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_acambaro_go),
                            contentDescription = "Logo Acámbaro Go",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                        )
                    }
                    Text(
                        text = "Acámbaro Go",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryGreen
                    )
                }

                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "Saltar",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "onboarding_slide"
            ) { index ->
                val slide = slides[index]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (slide.isLogoCard) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = slide.localResId ?: R.drawable.logo_acambaro_go),
                                    contentDescription = slide.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(188.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                )
                            }
                        } else if (slide.localResId != null) {
                            Image(
                                painter = painterResource(id = slide.localResId),
                                contentDescription = slide.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                        } else {
                            RemoteImage(
                                url = slide.imageUrl,
                                contentDescription = slide.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(224.dp)
                            )
                        }
                    }

                    PillBadge(
                        text = slide.badgeText,
                        backgroundColor = if (slide.badgeIsOrange) SecondaryContainer else PrimaryContainer,
                        contentColor = if (slide.badgeIsOrange) SecondaryTerracotta else PrimaryGreen,
                        icon = when {
                            slide.isLogoCard -> Icons.Filled.Verified
                            slide.badgeIsOrange -> Icons.Filled.Sell
                            else -> Icons.Filled.LocationOn
                        }
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = slide.body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                slides.indices.forEach { i ->
                    val active = i == currentIndex
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { currentIndex = i }
                            .padding(vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(10.dp)
                                .width(if (active) 28.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (active) PrimaryGreen else OutlineVariantSage)
                        )
                    }
                }
            }

            PrimaryOrangeButton(
                text = if (currentIndex == slides.lastIndex) "Comenzar en Acámbaro Go" else "Siguiente",
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                testTag = "onboarding_next_button",
                onClick = {
                    if (currentIndex < slides.lastIndex) {
                        currentIndex += 1
                    } else {
                        onFinished()
                    }
                }
            )
        }
    }
}
