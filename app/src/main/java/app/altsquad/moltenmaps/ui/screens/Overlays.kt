package app.altsquad.moltenmaps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subway
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.Straight
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.altsquad.moltenmaps.core.model.CoordFormat
import app.altsquad.moltenmaps.core.model.MapLayer
import app.altsquad.moltenmaps.core.model.OsmPlaceDraft
import app.altsquad.moltenmaps.core.model.PlaceDetails
import app.altsquad.moltenmaps.core.model.RouteSummary
import app.altsquad.moltenmaps.core.model.TurnType
import app.altsquad.moltenmaps.ui.components.formatCoordinates
import app.altsquad.moltenmaps.ui.components.formatDistance
import app.altsquad.moltenmaps.ui.theme.LocalMoltenMapColors
import app.altsquad.moltenmaps.ui.theme.MoltenRadii
import app.altsquad.moltenmaps.ui.theme.segmentedShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlacePageSheet(
    place: PlaceDetails,
    expanded: Boolean,
    isBookmarked: Boolean,
    metricUnits: Boolean,
    coordFormat: CoordFormat,
    onToggleExpand: () -> Unit,
    onClose: () -> Unit,
    onRouteTo: () -> Unit,
    onRouteFrom: () -> Unit,
    onAddStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onEditOsm: () -> Unit,
    onCycleCoordFormat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = MoltenRadii.SheetTop, topEnd = MoltenRadii.SheetTop),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .then(if (expanded) Modifier.verticalScroll(rememberScrollState()) else Modifier),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(top = 10.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f).clickable(onClick = onToggleExpand)) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(place.category)
                            append(" · ")
                            append(formatDistance(place.distanceMeters, metricUnits))
                            if (place.rating != null) {
                                append(" · ")
                                append("%.1f".format(place.rating))
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть")
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onRouteTo,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).height(46.dp),
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Маршрут")
                }
                FilledTonalIconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(46.dp),
                ) {
                    Icon(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Сохранить",
                    )
                }
                FilledTonalIconButton(
                    onClick = onShare,
                    modifier = Modifier.size(46.dp),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Поделиться")
                }
            }

            if (expanded) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(onClick = onRouteFrom, shape = CircleShape, modifier = Modifier.weight(1f)) {
                        Text("Отсюда")
                    }
                    FilledTonalButton(onClick = onAddStop, shape = CircleShape, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AddLocationAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Остановка")
                    }
                }

                if (!place.description.isNullOrBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = place.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                if (place.amenities.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        place.amenities.forEach { tag ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                val infoRows = buildList {
                    add(Triple(Icons.Rounded.MyLocation, "Адрес", place.address))
                    place.openingHours?.let { add(Triple(Icons.Rounded.Schedule, "Часы работы", it)) }
                    place.phone?.let { add(Triple(Icons.Rounded.Phone, "Телефон", it)) }
                    place.website?.let { add(Triple(Icons.Rounded.Public, "Сайт", it)) }
                    place.elevationMeters?.let { add(Triple(Icons.Rounded.Terrain, "Высота", "$it м")) }
                    add(Triple(Icons.Rounded.Star, "Координаты (${coordFormat.label})", formatCoordinates(place.location, coordFormat)))
                }
                Column(verticalArrangement = Arrangement.spacedBy(MoltenRadii.SegmentGap)) {
                    infoRows.forEachIndexed { idx, (icon, label, value) ->
                        val isCoords = idx == infoRows.lastIndex
                        Surface(
                            shape = segmentedShape(idx, infoRows.size),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(segmentedShape(idx, infoRows.size))
                                .then(if (isCoords) Modifier.clickable(onClick = onCycleCoordFormat) else Modifier),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                if (place.isEditableOsm) {
                    Spacer(Modifier.height(12.dp))
                    FilledTonalButton(
                        onClick = onEditOsm,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                    ) {
                        Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Редактировать в OSM")
                    }
                }
                Spacer(Modifier.height(12.dp))
            } else {
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayersSheet(
    activeLayers: Set<MapLayer>,
    onToggleLayer: (MapLayer) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = MoltenRadii.SheetTop, topEnd = MoltenRadii.SheetTop),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(MoltenRadii.SegmentGap),
        ) {
            Text(
                text = "Слои карты",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
            )
            val layers = listOf(
                Triple(MapLayer.DEFAULT, "Базовый стиль с дорогами и адресами", Icons.Rounded.Layers),
                Triple(MapLayer.OUTDOOR, "Тропы, кемпинги, источники, вершины", Icons.Rounded.Landscape),
                Triple(MapLayer.SUBWAY, "Схемы метро и лёгкого рельсового транспорта", Icons.Rounded.Subway),
                Triple(MapLayer.ISOLINES, "Линии высот с шагом 100 м", Icons.Rounded.Terrain),
            )
            layers.forEachIndexed { idx, (layer, subtitle, icon) ->
                val enabled = layer in activeLayers
                Surface(
                    shape = segmentedShape(idx, layers.size),
                    color = if (enabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(segmentedShape(idx, layers.size))
                        .clickable { onToggleLayer(layer) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (enabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(layer.title, style = MaterialTheme.typography.titleMedium)
                            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = enabled, onCheckedChange = { onToggleLayer(layer) })
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OsmEditorSheet(
    place: PlaceDetails,
    onSave: (OsmPlaceDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(place.name) }
    var category by remember { mutableStateOf(place.category) }
    var hours by remember { mutableStateOf(place.openingHours.orEmpty()) }
    var phone by remember { mutableStateOf(place.phone.orEmpty()) }
    var website by remember { mutableStateOf(place.website.orEmpty()) }
    var hasWifi by remember { mutableStateOf("Wi-Fi" in place.amenities) }
    var accessible by remember { mutableStateOf("Доступная среда" in place.amenities) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = MoltenRadii.SheetTop, topEnd = MoltenRadii.SheetTop),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Редактор OpenStreetMap", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Категория") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Часы работы") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Телефон") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Сайт") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(MoltenRadii.SegmentGap)) {
                Surface(shape = segmentedShape(0, 2), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Есть Wi-Fi", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        Switch(checked = hasWifi, onCheckedChange = { hasWifi = it })
                    }
                }
                Surface(shape = segmentedShape(1, 2), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Доступная среда", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        Switch(checked = accessible, onCheckedChange = { accessible = it })
                    }
                }
            }

            Button(
                onClick = {
                    onSave(OsmPlaceDraft(place.id, name, category, hours, phone, website, hasWifi, accessible))
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text("Сохранить правку")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun NavigationOverlay(
    route: RouteSummary,
    stepIndex: Int,
    currentSpeedKmh: Int,
    speedLimitKmh: Int,
    showSpeedLimit: Boolean,
    isMuted: Boolean,
    metricUnits: Boolean,
    onToggleMute: () -> Unit,
    onNextStep: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mapColors = LocalMoltenMapColors.current
    val step = route.steps.getOrElse(stepIndex) { route.steps.last() }
    val turnIcon = when (step.turnType) {
        TurnType.LEFT, TurnType.SHARP_LEFT -> Icons.Rounded.TurnLeft
        TurnType.RIGHT, TurnType.SHARP_RIGHT -> Icons.Rounded.TurnRight
        TurnType.ARRIVE -> Icons.Rounded.Flag
        else -> Icons.Rounded.Straight
    }
    val overLimit = currentSpeedKmh > speedLimitKmh

    Column(modifier = modifier.fillMaxWidth()) {
        // Top maneuver card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clickable(onClick = onNextStep),
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(turnIcon, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatDistance(step.distanceMeters, metricUnits),
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "${step.instruction} · ${step.streetName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 2,
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Speed + mute row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (overLimit) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "$currentSpeedKmh",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                            color = if (overLimit) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (metricUnits) "км/ч" else "ми/ч",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (showSpeedLimit) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(mapColors.speedOverLimit)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$speedLimitKmh",
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                color = Color.Black,
                            )
                        }
                    }
                }
            }

            FilledTonalIconButton(
                onClick = onToggleMute,
                modifier = Modifier.size(52.dp),
            ) {
                Icon(
                    if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = "Голосовые подсказки",
                )
            }
        }

        // Bottom ETA bar
        Surface(
            shape = RoundedCornerShape(topStart = MoltenRadii.SheetTop, topEnd = MoltenRadii.SheetTop),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${route.durationMinutes} мин · ${route.etaLabel}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = formatDistance(route.distanceMeters, metricUnits),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = onStop,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Стоп")
                }
            }
        }
    }
}
