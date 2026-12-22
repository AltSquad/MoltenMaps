package app.altsquad.moltenmaps.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.altsquad.moltenmaps.core.model.GeoPoint
import app.altsquad.moltenmaps.core.model.PlaceDetails
import app.altsquad.moltenmaps.core.model.RouteAvoidanceOptions
import app.altsquad.moltenmaps.core.model.RouteSummary
import app.altsquad.moltenmaps.core.model.TravelMode
import app.altsquad.moltenmaps.ui.components.formatDistance
import app.altsquad.moltenmaps.ui.theme.MoltenRadii
import app.altsquad.moltenmaps.ui.theme.segmentedShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutePlanningScreen(
    origin: PlaceDetails?,
    destination: PlaceDetails?,
    stops: List<PlaceDetails>,
    travelMode: TravelMode,
    avoidance: RouteAvoidanceOptions,
    route: RouteSummary?,
    metricUnits: Boolean,
    places: List<PlaceDetails>,
    onSelectMode: (TravelMode) -> Unit,
    onSwap: () -> Unit,
    onRemoveStop: (Int) -> Unit,
    onPickDestination: (PlaceDetails) -> Unit,
    onUpdateAvoidance: ((RouteAvoidanceOptions) -> RouteAvoidanceOptions) -> Unit,
    onStartNavigation: () -> Unit,
    onFocusStep: (GeoPoint) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Маршрут", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = 4.dp))
        }

        item {
            // Mode selector
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TravelMode.entries.forEach { mode ->
                        val selected = mode == travelMode
                        val icon = when (mode) {
                            TravelMode.CAR -> Icons.Rounded.DirectionsCar
                            TravelMode.WALK -> Icons.Rounded.DirectionsWalk
                            TravelMode.BIKE -> Icons.Rounded.DirectionsBike
                            TravelMode.TRANSIT -> Icons.Rounded.DirectionsTransit
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { onSelectMode(mode) },
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = mode.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            // Origin / stops / destination card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Откуда: ${origin?.name ?: "Моё местоположение"}", style = MaterialTheme.typography.titleMedium)
                        stops.forEachIndexed { idx, stop ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Остановка: ${stop.name}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onRemoveStop(idx) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(
                            "Куда: ${destination?.name ?: "Выберите точку ниже"}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (destination != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onSwap) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Поменять местами")
                    }
                }
            }
        }

        item {
            Text("Избегать на маршруте", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = avoidance.avoidTolls, onClick = { onUpdateAvoidance { it.copy(avoidTolls = !it.avoidTolls) } }, label = { Text("Платные") }, shape = CircleShape, border = null)
                FilterChip(selected = avoidance.avoidUnpaved, onClick = { onUpdateAvoidance { it.copy(avoidUnpaved = !it.avoidUnpaved) } }, label = { Text("Грунт") }, shape = CircleShape, border = null)
                FilterChip(selected = avoidance.avoidStairs, onClick = { onUpdateAvoidance { it.copy(avoidStairs = !it.avoidStairs) } }, label = { Text("Лестницы") }, shape = CircleShape, border = null)
                FilterChip(selected = avoidance.avoidFerries, onClick = { onUpdateAvoidance { it.copy(avoidFerries = !it.avoidFerries) } }, label = { Text("Паромы") }, shape = CircleShape, border = null)
                FilterChip(selected = avoidance.avoidMotorways, onClick = { onUpdateAvoidance { it.copy(avoidMotorways = !it.avoidMotorways) } }, label = { Text("Магистрали") }, shape = CircleShape, border = null)
            }
        }

        if (route != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${route.durationMinutes} мин · ${formatDistance(route.distanceMeters, metricUnits)}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    "Прибытие в ${route.etaLabel} · +${route.ascentMeters} м / −${route.descentMeters} м",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            Button(onClick = onStartNavigation, shape = CircleShape) {
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Поехали")
                            }
                        }

                        if (route.mode == TravelMode.WALK || route.mode == TravelMode.BIKE) {
                            val strokeColor = MaterialTheme.colorScheme.primary
                            Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                                val pts = route.elevationProfile
                                if (pts.size >= 2) {
                                    val path = Path()
                                    pts.forEachIndexed { idx, v ->
                                        val x = size.width * idx / (pts.lastIndex.toFloat())
                                        val y = size.height * (1f - v.coerceIn(0.05f, 0.95f))
                                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(path, color = strokeColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Предпросмотр шагов", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            itemsIndexed(route.steps) { idx, step ->
                Surface(
                    shape = segmentedShape(idx, route.steps.size),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(segmentedShape(idx, route.steps.size))
                        .clickable { onFocusStep(step.point) },
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.instruction, style = MaterialTheme.typography.titleMedium)
                            Text(step.streetName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(formatDistance(step.distanceMeters, metricUnits), style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"))
                    }
                }
            }
        } else {
            item {
                Text("Куда поехать", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            itemsIndexed(places.take(5)) { idx, place ->
                Surface(
                    shape = segmentedShape(idx, 5),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(segmentedShape(idx, 5))
                        .clickable { onPickDestination(place) },
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(place.name, style = MaterialTheme.typography.titleMedium)
                            Text(place.address, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(formatDistance(place.distanceMeters, metricUnits), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
