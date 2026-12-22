package app.altsquad.moltenmaps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.altsquad.moltenmaps.core.model.LocationFollowMode
import app.altsquad.moltenmaps.core.model.PlaceCategory
import app.altsquad.moltenmaps.core.model.ThemeMode
import app.altsquad.moltenmaps.ui.components.MapCanvasView
import app.altsquad.moltenmaps.ui.components.MoltenFloatingNavBar
import app.altsquad.moltenmaps.ui.components.MoltenLogoPlaceholder
import app.altsquad.moltenmaps.ui.components.formatDuration
import app.altsquad.moltenmaps.ui.screens.FavoritesScreen
import app.altsquad.moltenmaps.ui.screens.LayersSheet
import app.altsquad.moltenmaps.ui.screens.MapsManagerScreen
import app.altsquad.moltenmaps.ui.screens.NavigationOverlay
import app.altsquad.moltenmaps.ui.screens.OsmEditorSheet
import app.altsquad.moltenmaps.ui.screens.PlacePageSheet
import app.altsquad.moltenmaps.ui.screens.RoutePlanningScreen
import app.altsquad.moltenmaps.ui.screens.SearchOverlay
import app.altsquad.moltenmaps.ui.screens.SettingsScreen
import app.altsquad.moltenmaps.ui.theme.MoltenMapsTheme
import app.altsquad.moltenmaps.ui.theme.MoltenRadii
import app.altsquad.moltenmaps.viewmodel.AppTab
import app.altsquad.moltenmaps.viewmodel.MoltenMapsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoltenMapsRoot()
        }
    }
}

@Composable
private fun MoltenMapsRoot(
    vm: MoltenMapsViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (state.settings.darkThemeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearMessage()
    }

    val bookmarkedIds = remember(state.bookmarkFolders) {
        state.bookmarkFolders.flatMap { it.placeIds }.toSet()
    }

    MoltenMapsTheme(
        darkTheme = darkTheme,
        dynamicColor = state.settings.monetEnabled,
        amoledMode = state.settings.amoledMode,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Persistent full-bleed map layer
            MapCanvasView(
                camera = state.camera,
                activeLayers = state.activeLayers,
                places = state.places,
                selectedPlace = state.selectedPlace,
                bookmarkedIds = bookmarkedIds,
                route = state.currentRoute,
                show3dBuildings = state.settings.show3dBuildings,
                isRecordingTrack = state.isRecordingTrack,
                onPan = vm::panMap,
                onZoom = vm::zoomBy,
                onPlaceTap = { vm.selectPlace(it, expand = false) },
                onLongPress = vm::onMapLongPress,
                modifier = Modifier.fillMaxSize(),
            )

            // Main tab surfaces
            if (state.activeTab == AppTab.MAP && !state.isNavigating && !state.isSearchOpen) {
                MapHudOverlay(
                    followMode = state.followMode,
                    bearing = state.camera.bearing,
                    zoom = state.camera.zoom,
                    isRecordingTrack = state.isRecordingTrack,
                    recordingSeconds = state.recordingSeconds,
                    selectedPlaceVisible = state.selectedPlace != null,
                    onOpenSearch = vm::openSearch,
                    onSelectCategory = { cat ->
                        vm.openSearch()
                        vm.selectCategory(cat)
                    },
                    onOpenLayers = { vm.toggleLayersSheet(true) },
                    onResetBearing = vm::resetBearing,
                    onZoomIn = { vm.zoomBy(0.75f) },
                    onZoomOut = { vm.zoomBy(-0.75f) },
                    onCycleFollow = vm::cycleFollowMode,
                    onToggleTrack = vm::toggleTrackRecording,
                )
            }

            if (state.activeTab != AppTab.MAP && !state.isNavigating) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    when (state.activeTab) {
                        AppTab.ROUTE -> RoutePlanningScreen(
                            origin = state.routeOrigin,
                            destination = state.routeDestination,
                            stops = state.routeStops,
                            travelMode = state.travelMode,
                            avoidance = state.avoidance,
                            route = state.currentRoute,
                            metricUnits = state.settings.useMetricUnits,
                            places = state.places,
                            onSelectMode = vm::setTravelMode,
                            onSwap = vm::swapRoutePoints,
                            onRemoveStop = vm::removeRouteStop,
                            onPickDestination = vm::planRouteTo,
                            onUpdateAvoidance = vm::updateAvoidance,
                            onStartNavigation = vm::startNavigation,
                            onFocusStep = vm::focusPoint,
                        )

                        AppTab.FAVORITES -> FavoritesScreen(
                            folders = state.bookmarkFolders,
                            tracks = state.recordedTracks,
                            places = state.places,
                            isRecordingTrack = state.isRecordingTrack,
                            recordingSeconds = state.recordingSeconds,
                            recordingDistanceMeters = state.recordingDistanceMeters,
                            metricUnits = state.settings.useMetricUnits,
                            onCreateFolder = vm::createFolder,
                            onToggleFolderVisibility = vm::toggleFolderVisibility,
                            onDeleteFolder = vm::deleteFolder,
                            onOpenPlace = { vm.selectPlace(it, expand = true) },
                            onToggleTrackRecording = vm::toggleTrackRecording,
                            onSaveTrack = vm::saveCurrentTrack,
                            onImportExport = vm::showMessage,
                        )

                        AppTab.MAPS -> MapsManagerScreen(
                            regions = state.offlineRegions,
                            storageLabel = state.settings.storageLabel,
                            onDownloadOrUpdate = vm::downloadOrUpdateRegion,
                            onUpdateAll = vm::updateAllRegions,
                            onDelete = vm::deleteRegion,
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            settings = state.settings,
                            onUpdateSettings = vm::updateSettings,
                            onCycleThemeMode = vm::cycleThemeMode,
                            onCycleCoordFormat = vm::cycleCoordFormat,
                            onNotify = vm::showMessage,
                        )

                        AppTab.MAP -> Unit
                    }
                }
            }

            // Place page bottom sheet on MAP tab
            val selectedPlace = state.selectedPlace
            if (state.activeTab == AppTab.MAP && selectedPlace != null && !state.isNavigating && !state.isSearchOpen) {
                PlacePageSheet(
                    place = selectedPlace,
                    expanded = state.isPlaceSheetExpanded,
                    isBookmarked = selectedPlace.id in bookmarkedIds,
                    metricUnits = state.settings.useMetricUnits,
                    coordFormat = state.settings.coordFormat,
                    onToggleExpand = { vm.setPlaceSheetExpanded(!state.isPlaceSheetExpanded) },
                    onClose = { vm.selectPlace(null) },
                    onRouteTo = { vm.planRouteTo(selectedPlace) },
                    onRouteFrom = { vm.planRouteFrom(selectedPlace) },
                    onAddStop = { vm.addRouteStop(selectedPlace) },
                    onToggleBookmark = { vm.toggleBookmark(selectedPlace.id) },
                    onShare = { vm.showMessage("Координаты скопированы: ${selectedPlace.name}") },
                    onEditOsm = { vm.openOsmEditor(selectedPlace) },
                    onCycleCoordFormat = vm::cycleCoordFormat,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }

            // Turn-by-turn navigation HUD
            val currentRoute = state.currentRoute
            if (state.isNavigating && currentRoute != null) {
                NavigationOverlay(
                    route = currentRoute,
                    stepIndex = state.navStepIndex,
                    currentSpeedKmh = state.currentSpeedKmh,
                    speedLimitKmh = state.speedLimitKmh,
                    showSpeedLimit = state.settings.showSpeedLimit,
                    isMuted = state.isVoiceMuted,
                    metricUnits = state.settings.useMetricUnits,
                    onToggleMute = vm::toggleVoiceMute,
                    onNextStep = vm::nextNavStep,
                    onStop = vm::stopNavigation,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Full-screen Search Overlay
            AnimatedVisibility(
                visible = state.isSearchOpen,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                SearchOverlay(
                    query = state.searchQuery,
                    selectedCategory = state.selectedCategory,
                    results = state.searchResults,
                    history = state.searchHistory,
                    metricUnits = state.settings.useMetricUnits,
                    onQueryChange = vm::updateSearchQuery,
                    onSubmit = vm::submitSearch,
                    onSelectCategory = vm::selectCategory,
                    onSelectPlace = { vm.selectPlace(it, expand = false) },
                    onClose = vm::closeSearch,
                )
            }

            // Floating bottom navigation bar
            if (!state.isNavigating && !state.isSearchOpen && !(state.activeTab == AppTab.MAP && state.selectedPlace != null)) {
                MoltenFloatingNavBar(
                    activeTab = state.activeTab,
                    onSelect = vm::selectTab,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp),
                )
            }

            // Snackbar above bottom bar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 16.dp, end = 16.dp),
            )

            // Bottom sheets
            if (state.showLayersSheet) {
                LayersSheet(
                    activeLayers = state.activeLayers,
                    onToggleLayer = vm::toggleLayer,
                    onDismiss = { vm.toggleLayersSheet(false) },
                )
            }

            state.editingOsmPlace?.let { place ->
                OsmEditorSheet(
                    place = place,
                    onSave = vm::submitOsmEdit,
                    onDismiss = vm::closeOsmEditor,
                )
            }
        }
    }
}

@Composable
private fun MapHudOverlay(
    followMode: LocationFollowMode,
    bearing: Float,
    zoom: Float,
    isRecordingTrack: Boolean,
    recordingSeconds: Int,
    selectedPlaceVisible: Boolean,
    onOpenSearch: () -> Unit,
    onSelectCategory: (PlaceCategory) -> Unit,
    onOpenLayers: () -> Unit,
    onResetBearing: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onCycleFollow: () -> Unit,
    onToggleTrack: () -> Unit,
) {
    val scaleLabel = when {
        zoom >= 16f -> "100 м"
        zoom >= 14.5f -> "250 м"
        zoom >= 13f -> "500 м"
        zoom >= 11.5f -> "1 км"
        else -> "2 км"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Top search capsule + quick category chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(MoltenRadii.SearchCapsule),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(MoltenRadii.SearchCapsule))
                    .clickable(onClick = onOpenSearch),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MoltenLogoPlaceholder(size = 30.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Поиск в MoltenMaps",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = "Поиск",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlaceCategory.entries.take(6).forEach { cat ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onSelectCategory(cat) },
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            if (isRecordingTrack) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleTrack),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                        )
                        Text(
                            text = "REC ${formatDuration(recordingSeconds)}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        // Scale bar on bottom-left
        if (!selectedPlaceVisible) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, bottom = 92.dp),
            ) {
                Text(
                    text = scaleLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        // Right-side map controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = if (selectedPlaceVisible) 210.dp else 92.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (bearing != 0f) {
                FilledTonalIconButton(
                    onClick = onResetBearing,
                    modifier = Modifier.size(46.dp),
                ) {
                    Icon(
                        Icons.Rounded.Explore,
                        contentDescription = "Сбросить север",
                        modifier = Modifier.rotate(-bearing),
                    )
                }
            }
            FilledTonalIconButton(
                onClick = onOpenLayers,
                modifier = Modifier.size(46.dp),
            ) {
                Icon(Icons.Rounded.Layers, contentDescription = "Слои карты")
            }
            FilledTonalIconButton(
                onClick = onZoomIn,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Приблизить")
            }
            FilledTonalIconButton(
                onClick = onZoomOut,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Отдалить")
            }
            FilledTonalIconButton(
                onClick = onToggleTrack,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (isRecordingTrack) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isRecordingTrack) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier.size(46.dp),
            ) {
                Icon(
                    Icons.Rounded.FiberManualRecord,
                    contentDescription = "Запись трека",
                    tint = if (isRecordingTrack) MaterialTheme.colorScheme.error else Color.Unspecified,
                )
            }
            FilledTonalIconButton(
                onClick = onCycleFollow,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.size(52.dp),
            ) {
                Icon(
                    imageVector = when (followMode) {
                        LocationFollowMode.FOLLOW_AND_ROTATE -> Icons.Rounded.Explore
                        LocationFollowMode.FOLLOW -> Icons.Rounded.GpsFixed
                        else -> Icons.Rounded.MyLocation
                    },
                    contentDescription = "Моё местоположение",
                )
            }
        }
    }
}
