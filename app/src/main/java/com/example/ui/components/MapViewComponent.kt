package com.example.ui.components

import android.preference.PreferenceManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import com.example.domain.model.LocationEntity
import com.example.domain.model.RiskLevel

@Composable
fun MapViewComponent(
    modifier: Modifier = Modifier,
    locations: List<LocationEntity>,
    selectedLocation: LocationEntity?,
    onLocationSelected: (LocationEntity) -> Unit,
    onMapLongClick: (GeoPoint) -> Unit
) {
    val context = LocalContext.current
    
    // Setup osmdroid configuration
    val mapConfig = remember {
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
        Configuration.getInstance().userAgentValue = context.packageName
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(15.0)
            }
        },
        update = { mapView ->
            mapView.overlays.clear()
            
            // Add markers
            locations.forEach { loc ->
                val marker = Marker(mapView)
                marker.position = GeoPoint(loc.latitude, loc.longitude)
                marker.title = loc.name
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                
                // Set icon based on risk? (Would need weather data passed in. Simplified for now)
                
                marker.setOnMarkerClickListener { _, _ ->
                    onLocationSelected(loc)
                    true
                }
                mapView.overlays.add(marker)
            }

            // Center on selected location
            selectedLocation?.let {
                mapView.controller.animateTo(GeoPoint(it.latitude, it.longitude))
            }
            
            mapView.invalidate()
        }
    )
}
