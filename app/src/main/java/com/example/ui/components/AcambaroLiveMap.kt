package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.location.GeoPoint
import com.example.location.LocationTracker
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SurfaceContainerLowest
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun AcambaroLiveMap(
    riderPoint: GeoPoint?,
    pickupPoint: GeoPoint? = null,
    dropoffPoint: GeoPoint? = null,
    label: String = "Ubicación en vivo · Acámbaro",
    height: Dp = 180.dp,
    modifier: Modifier = Modifier
) {
    val mapsConfigured = BuildConfig.MAPS_API_KEY.isNotBlank() &&
        !BuildConfig.MAPS_API_KEY.contains("YOUR_", ignoreCase = true)

    val focusPoint = riderPoint ?: pickupPoint ?: dropoffPoint ?: LocationTracker.ACAMBARO_CENTER

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PrimaryContainer.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(18.dp))
    ) {
        if (mapsConfigured) {
            val cameraState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(LatLng(focusPoint.lat, focusPoint.lng), 15f)
            }
            LaunchedEffect(riderPoint?.lat, riderPoint?.lng) {
                riderPoint?.let {
                    cameraState.animate(
                        CameraUpdateFactory.newLatLngZoom(LatLng(it.lat, it.lng), 15.5f)
                    )
                }
            }
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
            ) {
                pickupPoint?.let {
                    Marker(
                        state = MarkerState(position = LatLng(it.lat, it.lng)),
                        title = "Punto de recolección"
                    )
                }
                dropoffPoint?.let {
                    Marker(
                        state = MarkerState(position = LatLng(it.lat, it.lng)),
                        title = "Destino"
                    )
                }
                riderPoint?.let {
                    Marker(
                        state = MarkerState(position = LatLng(it.lat, it.lng)),
                        title = "Repartidor / Conductor en camino"
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PrimaryContainer.copy(alpha = 0.7f), SurfaceContainerLowest)
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (riderPoint != null) Icons.Filled.MyLocation else Icons.Filled.LocationOn,
                        contentDescription = label,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PrimaryGreen
                    )
                    Text(
                        text = if (riderPoint != null) {
                            "GPS activo: %.4f, %.4f".format(riderPoint.lat, riderPoint.lng)
                        } else {
                            "Mapa listo · Configura MAPS_API_KEY en Secrets"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
