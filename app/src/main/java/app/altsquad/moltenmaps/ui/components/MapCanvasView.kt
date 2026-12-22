package app.altsquad.moltenmaps.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import app.altsquad.moltenmaps.core.model.GeoPoint
import app.altsquad.moltenmaps.core.model.MapCameraState
import app.altsquad.moltenmaps.core.model.MapLayer
import app.altsquad.moltenmaps.core.model.PlaceDetails
import app.altsquad.moltenmaps.core.model.RouteSummary
import app.altsquad.moltenmaps.core.model.TravelMode
import app.altsquad.moltenmaps.ui.theme.LocalMoltenMapColors
import kotlin.math.hypot
import kotlin.math.pow

/**
 * Interactive vector-preview map host designed as a clean-room stand-in for the
 * CoMaps SurfaceView (MapView). Renders roads, parks, river, isolines, subway layer,
 * 3D-like building footprints, POI pins, GPS position, and active route polyline.
 */
@Composable
fun MapCanvasView(
    camera: MapCameraState,
    activeLayers: Set<MapLayer>,
    places: List<PlaceDetails>,
    selectedPlace: PlaceDetails?,
    bookmarkedIds: Set<String>,
    route: RouteSummary?,
    show3dBuildings: Boolean,
    isRecordingTrack: Boolean,
    onPan: (Double, Double) -> Unit,
    onZoom: (Float) -> Unit,
    onPlaceTap: (PlaceDetails) -> Unit,
    onLongPress: (GeoPoint) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mapColors = LocalMoltenMapColors.current
    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(camera.zoom) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val scale = pxPerDegree(camera.zoom)
                    onPan(pan.y / scale, -pan.x / scale)
                    if (zoom != 1f) {
                        onZoom((zoom - 1f) * 2.2f)
                    }
                }
            }
            .pointerInput(places, camera) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        val scale = pxPerDegree(camera.zoom)
                        val hit = places.minByOrNull { place ->
                            val pt = project(place.location, camera.center, scale, Offset(size.width / 2f, size.height / 2f))
                            hypot(pt.x - tapOffset.x, pt.y - tapOffset.y)
                        }
                        if (hit != null) {
                            val pt = project(hit.location, camera.center, scale, Offset(size.width / 2f, size.height / 2f))
                            if (hypot(pt.x - tapOffset.x, pt.y - tapOffset.y) <= 34.dp.toPx()) {
                                onPlaceTap(hit)
                            }
                        }
                    },
                    onLongPress = { offset ->
                        val scale = pxPerDegree(camera.zoom)
                        val geo = unproject(offset, camera.center, scale, Offset(size.width / 2f, size.height / 2f))
                        onLongPress(geo)
                    },
                )
            }
    ) {
        val centerPx = Offset(size.width / 2f, size.height / 2f)
        val scale = pxPerDegree(camera.zoom)
        val outdoor = MapLayer.OUTDOOR in activeLayers

        drawRect(color = if (outdoor) mapColors.mapPark.copy(alpha = 0.55f) else mapColors.mapBackground)

        rotate(degrees = -camera.bearing, pivot = centerPx) {
            // River
            val riverPath = Path().apply {
                val p0 = project(GeoPoint(54.792, 32.012), camera.center, scale, centerPx)
                val p1 = project(GeoPoint(54.789, 32.038), camera.center, scale, centerPx)
                val p2 = project(GeoPoint(54.791, 32.062), camera.center, scale, centerPx)
                val p3 = project(GeoPoint(54.785, 32.090), camera.center, scale, centerPx)
                moveTo(p0.x, p0.y)
                cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
            }
            drawPath(
                path = riverPath,
                color = mapColors.mapWater,
                style = Stroke(width = 36.dp.toPx() * (camera.zoom / 13.5f), cap = StrokeCap.Round),
            )

            // Parks
            listOf(
                GeoPoint(54.7798, 32.0419) to 0.0055,
                GeoPoint(54.7712, 32.0285) to 0.0075,
                GeoPoint(54.7872, 32.0610) to 0.0042,
            ).forEach { (pt, radiusDeg) ->
                val o = project(pt, camera.center, scale, centerPx)
                drawCircle(
                    color = mapColors.mapPark,
                    radius = (radiusDeg * scale).toFloat(),
                    center = o,
                )
            }

            // Contour isolines
            if (MapLayer.ISOLINES in activeLayers || outdoor) {
                for (i in 0..5) {
                    val o = project(GeoPoint(54.780 + i * 0.0025, 32.046), camera.center, scale, centerPx)
                    drawOval(
                        color = mapColors.mapContour.copy(alpha = 0.45f),
                        topLeft = Offset(o.x - (140 + i * 48).dp.toPx(), o.y - (70 + i * 24).dp.toPx()),
                        size = Size((280 + i * 96).dp.toPx(), (140 + i * 48).dp.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            // Building blocks
            if (show3dBuildings) {
                val blocks = listOf(
                    GeoPoint(54.784, 32.044), GeoPoint(54.782, 32.048),
                    GeoPoint(54.786, 32.049), GeoPoint(54.778, 32.047),
                    GeoPoint(54.776, 32.052), GeoPoint(54.783, 32.039),
                )
                blocks.forEachIndexed { idx, gp ->
                    val o = project(gp, camera.center, scale, centerPx)
                    val w = (26 + (idx % 3) * 10).dp.toPx()
                    val h = (18 + (idx % 2) * 12).dp.toPx()
                    drawRect(
                        color = mapColors.mapBuilding.copy(alpha = 0.9f),
                        topLeft = Offset(o.x - w / 2f, o.y - h / 2f),
                        size = Size(w, h),
                    )
                }
            }

            // Minor street grid
            for (i in -6..6) {
                val lat = 54.7826 + i * 0.0038
                val a = project(GeoPoint(lat, 32.005), camera.center, scale, centerPx)
                val b = project(GeoPoint(lat, 32.090), camera.center, scale, centerPx)
                drawLine(mapColors.mapRoadMinor, a, b, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            }
            for (i in -6..6) {
                val lon = 32.0453 + i * 0.0055
                val a = project(GeoPoint(54.758, lon), camera.center, scale, centerPx)
                val b = project(GeoPoint(54.808, lon), camera.center, scale, centerPx)
                drawLine(mapColors.mapRoadMinor, a, b, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            }

            // Major roads
            val majors = listOf(
                GeoPoint(54.770, 32.035) to GeoPoint(54.795, 32.058),
                GeoPoint(54.782, 32.015) to GeoPoint(54.784, 32.082),
            )
            majors.forEach { (start, end) ->
                drawLine(
                    color = mapColors.mapRoadMajor,
                    start = project(start, camera.center, scale, centerPx),
                    end = project(end, camera.center, scale, centerPx),
                    strokeWidth = 7.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Subway / transit overlay
            if (MapLayer.SUBWAY in activeLayers) {
                val linePath = Path().apply {
                    val s0 = project(GeoPoint(54.773, 32.028), camera.center, scale, centerPx)
                    val s1 = project(GeoPoint(54.782, 32.045), camera.center, scale, centerPx)
                    val s2 = project(GeoPoint(54.789, 32.058), camera.center, scale, centerPx)
                    moveTo(s0.x, s0.y)
                    lineTo(s1.x, s1.y)
                    lineTo(s2.x, s2.y)
                }
                drawPath(linePath, color = mapColors.mapSubwayLine, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                listOf(GeoPoint(54.773, 32.028), GeoPoint(54.782, 32.045), GeoPoint(54.789, 32.058)).forEach { gp ->
                    val o = project(gp, camera.center, scale, centerPx)
                    drawCircle(Color.White, 6.dp.toPx(), o)
                    drawCircle(mapColors.mapSubwayLine, 4.dp.toPx(), o)
                }
            }

            // Recorded track highlight
            if (isRecordingTrack) {
                val trackPath = Path().apply {
                    val t0 = project(GeoPoint(54.780, 32.042), camera.center, scale, centerPx)
                    val t1 = project(GeoPoint(54.7815, 32.044), camera.center, scale, centerPx)
                    val t2 = project(GeoPoint(54.7826, 32.0453), camera.center, scale, centerPx)
                    moveTo(t0.x, t0.y)
                    lineTo(t1.x, t1.y)
                    lineTo(t2.x, t2.y)
                }
                drawPath(trackPath, color = mapColors.trackRecording, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
            }

            // Active route polyline
            if (route != null && route.polyline.size >= 2) {
                val routeColor = when (route.mode) {
                    TravelMode.CAR -> mapColors.routeCar
                    TravelMode.WALK -> mapColors.routeWalk
                    TravelMode.BIKE -> mapColors.routeBike
                    TravelMode.TRANSIT -> mapColors.routeTransit
                }
                val pathEffect = when (route.mode) {
                    TravelMode.WALK -> PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                    TravelMode.BIKE -> PathEffect.dashPathEffect(floatArrayOf(22f, 10f), 0f)
                    else -> null
                }
                val path = Path().apply {
                    route.polyline.forEachIndexed { idx, gp ->
                        val o = project(gp, camera.center, scale, centerPx)
                        if (idx == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color.Black.copy(alpha = 0.22f),
                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = path,
                    color = routeColor,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = pathEffect),
                )
            }

            // POI Pins
            places.forEach { place ->
                val isSelected = selectedPlace?.id == place.id
                val isSaved = place.id in bookmarkedIds
                val o = project(place.location, camera.center, scale, centerPx)
                val pinColor = when {
                    isSelected -> primaryColor
                    isSaved -> mapColors.pinSaved
                    else -> mapColors.pinDefault
                }
                if (isSelected) {
                    drawCircle(color = primaryColor.copy(alpha = 0.24f), radius = 22.dp.toPx(), center = o)
                }
                drawCircle(color = Color.White, radius = if (isSelected) 12.dp.toPx() else 9.dp.toPx(), center = o)
                drawCircle(color = pinColor, radius = if (isSelected) 9.dp.toPx() else 6.5.dp.toPx(), center = o)
            }

            // My GPS position marker
            val myPos = project(GeoPoint(54.7826, 32.0453), camera.center, scale, centerPx)
            drawCircle(color = Color(0xFF1A73E8).copy(alpha = 0.18f), radius = 24.dp.toPx(), center = myPos)
            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = myPos)
            drawCircle(color = Color(0xFF1A73E8), radius = 6.dp.toPx(), center = myPos)
        }
    }
}

private fun pxPerDegree(zoom: Float): Double = 1400.0 * 2.0.pow((zoom - 13.5f).toDouble())

private fun project(point: GeoPoint, center: GeoPoint, scale: Double, centerPx: Offset): Offset {
    val dx = (point.lon - center.lon) * scale
    val dy = -(point.lat - center.lat) * scale
    return Offset(centerPx.x + dx.toFloat(), centerPx.y + dy.toFloat())
}

private fun unproject(offset: Offset, center: GeoPoint, scale: Double, centerPx: Offset): GeoPoint {
    val lon = center.lon + (offset.x - centerPx.x) / scale
    val lat = center.lat - (offset.y - centerPx.y) / scale
    return GeoPoint(lat, lon)
}
