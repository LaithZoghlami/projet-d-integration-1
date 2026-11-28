package com.mototaxi.app.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mototaxi.app.ui.theme.BorderGray
import com.mototaxi.app.ui.theme.DarkBg
import com.mototaxi.app.ui.theme.PrimaryYellow
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun GrandTunisMap(
    originLat: Double,
    originLng: Double,
    destLat: Double,
    destLng: Double,
    originTitle: String = "Départ",
    destTitle: String = "Destination",
    height: Dp = 230.dp,
    onMapTap: ((Double, Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(13.0)
            controller.setCenter(GeoPoint((originLat + destLat) / 2.0, (originLng + destLng) / 2.0))
        }
    }

    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    view.overlays.clear()

                    if (onMapTap != null) {
                        view.overlays.add(
                            MapEventsOverlay(object : MapEventsReceiver {
                                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                                    onMapTap(p.latitude, p.longitude)
                                    return true
                                }

                                override fun longPressHelper(p: GeoPoint): Boolean = false
                            })
                        )
                    }

                    val originPoint = GeoPoint(originLat, originLng)
                    val destPoint = GeoPoint(destLat, destLng)

                    // Route polyline
                    val line = Polyline().apply {
                        setPoints(listOf(originPoint, destPoint))
                        outlinePaint.color = AndroidColor.parseColor("#1A1A1A")
                        outlinePaint.strokeWidth = 9f
                    }
                    view.overlays.add(line)

                    // Origin marker
                    val originMarker = Marker(view).apply {
                        position = originPoint
                        title = originTitle
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    view.overlays.add(originMarker)

                    // Destination marker
                    val destMarker = Marker(view).apply {
                        position = destPoint
                        title = destTitle
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    view.overlays.add(destMarker)

                    // Center between origin & destination
                    val midLat = (originLat + destLat) / 2.0
                    val midLng = (originLng + destLng) / 2.0
                    view.controller.animateTo(GeoPoint(midLat, midLng))
                    view.invalidate()
                }
            )

            if (onMapTap != null) {
                Surface(
                    color = DarkBg.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Touchez la carte pour choisir la destination",
                        color = PrimaryYellow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
