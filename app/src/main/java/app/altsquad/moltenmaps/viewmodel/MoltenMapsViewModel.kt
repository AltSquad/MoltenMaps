package app.altsquad.moltenmaps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.altsquad.moltenmaps.core.engine.MoltenMapsEngine
import app.altsquad.moltenmaps.core.engine.OfflinePreviewEngine
import app.altsquad.moltenmaps.core.model.BookmarkFolder
import app.altsquad.moltenmaps.core.model.CoordFormat
import app.altsquad.moltenmaps.core.model.GeoPoint
import app.altsquad.moltenmaps.core.model.LocationFollowMode
import app.altsquad.moltenmaps.core.model.MapCameraState
import app.altsquad.moltenmaps.core.model.MapLayer
import app.altsquad.moltenmaps.core.model.MoltenSettingsState
import app.altsquad.moltenmaps.core.model.OfflineRegion
import app.altsquad.moltenmaps.core.model.OsmPlaceDraft
import app.altsquad.moltenmaps.core.model.PlaceCategory
import app.altsquad.moltenmaps.core.model.PlaceDetails
import app.altsquad.moltenmaps.core.model.RecordedTrack
import app.altsquad.moltenmaps.core.model.RouteAvoidanceOptions
import app.altsquad.moltenmaps.core.model.RouteSummary
import app.altsquad.moltenmaps.core.model.ThemeMode
import app.altsquad.moltenmaps.core.model.TravelMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    MAP("Карта"),
    ROUTE("Маршрут"),
    FAVORITES("Избранное"),
    MAPS("Карты"),
    SETTINGS("Настройки"),
}

data class MoltenMapsUiState(
    val activeTab: AppTab = AppTab.MAP,
    val camera: MapCameraState = MapCameraState(),
    val activeLayers: Set<MapLayer> = setOf(MapLayer.DEFAULT, MapLayer.ISOLINES),
    val followMode: LocationFollowMode = LocationFollowMode.FOLLOW,
    val places: List<PlaceDetails> = emptyList(),
    val selectedPlace: PlaceDetails? = null,
    val isPlaceSheetExpanded: Boolean = false,
    val showLayersSheet: Boolean = false,
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: PlaceCategory? = null,
    val searchResults: List<PlaceDetails> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val routeOrigin: PlaceDetails? = null,
    val routeDestination: PlaceDetails? = null,
    val routeStops: List<PlaceDetails> = emptyList(),
    val travelMode: TravelMode = TravelMode.CAR,
    val avoidance: RouteAvoidanceOptions = RouteAvoidanceOptions(),
    val currentRoute: RouteSummary? = null,
    val isNavigating: Boolean = false,
    val navStepIndex: Int = 0,
    val isVoiceMuted: Boolean = false,
    val currentSpeedKmh: Int = 42,
    val speedLimitKmh: Int = 60,
    val bookmarkFolders: List<BookmarkFolder> = emptyList(),
    val recordedTracks: List<RecordedTrack> = emptyList(),
    val offlineRegions: List<OfflineRegion> = emptyList(),
    val isRecordingTrack: Boolean = false,
    val recordingSeconds: Int = 0,
    val recordingDistanceMeters: Int = 0,
    val editingOsmPlace: PlaceDetails? = null,
    val settings: MoltenSettingsState = MoltenSettingsState(),
    val statusMessage: String? = null,
)

class MoltenMapsViewModel(
    val engine: MoltenMapsEngine = OfflinePreviewEngine(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoltenMapsUiState())
    val uiState: StateFlow<MoltenMapsUiState> = _uiState.asStateFlow()

    private var recordTickerJob: Job? = null

    init {
        viewModelScope.launch {
            engine.cameraState.collect { cam -> _uiState.update { it.copy(camera = cam) } }
        }
        viewModelScope.launch {
            engine.activeLayers.collect { layers -> _uiState.update { it.copy(activeLayers = layers) } }
        }
        viewModelScope.launch {
            engine.followMode.collect { mode -> _uiState.update { it.copy(followMode = mode) } }
        }
        viewModelScope.launch {
            engine.places.collect { list ->
                _uiState.update { state ->
                    val updatedSelected = state.selectedPlace?.let { sel -> list.find { it.id == sel.id } ?: sel }
                    val results = if (state.searchQuery.isNotBlank()) {
                        engine.search(state.searchQuery)
                    } else if (state.selectedCategory != null) {
                        engine.searchByCategory(state.selectedCategory)
                    } else {
                        list
                    }
                    state.copy(
                        places = list,
                        selectedPlace = updatedSelected,
                        searchResults = results,
                        routeOrigin = state.routeOrigin ?: defaultMyLocationPlace(),
                    )
                }
            }
        }
        viewModelScope.launch {
            engine.bookmarkFolders.collect { f -> _uiState.update { it.copy(bookmarkFolders = f) } }
        }
        viewModelScope.launch {
            engine.recordedTracks.collect { t -> _uiState.update { it.copy(recordedTracks = t) } }
        }
        viewModelScope.launch {
            engine.offlineRegions.collect { r -> _uiState.update { it.copy(offlineRegions = r) } }
        }
        viewModelScope.launch {
            engine.searchHistory.collect { h -> _uiState.update { it.copy(searchHistory = h) } }
        }
        viewModelScope.launch {
            engine.isRecordingTrack.collect { rec ->
                _uiState.update { it.copy(isRecordingTrack = rec) }
                if (rec) startRecordTicker() else recordTickerJob?.cancel()
            }
        }
        viewModelScope.launch {
            engine.recordingSeconds.collect { s -> _uiState.update { it.copy(recordingSeconds = s) } }
        }
        viewModelScope.launch {
            engine.recordingDistanceMeters.collect { d -> _uiState.update { it.copy(recordingDistanceMeters = d) } }
        }
    }

    private fun startRecordTicker() {
        recordTickerJob?.cancel()
        recordTickerJob = viewModelScope.launch {
            while (_uiState.value.isRecordingTrack) {
                delay(1000)
                _uiState.update {
                    it.copy(
                        recordingSeconds = it.recordingSeconds + 1,
                        recordingDistanceMeters = it.recordingDistanceMeters + 2,
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                isSearchOpen = false,
                showLayersSheet = false,
            )
        }
    }

    fun toggleLayersSheet(visible: Boolean) {
        _uiState.update { it.copy(showLayersSheet = visible) }
    }

    fun toggleLayer(layer: MapLayer) = engine.toggleLayer(layer)
    fun panMap(dLat: Double, dLon: Double) = engine.panBy(dLat, dLon)
    fun zoomBy(delta: Float) = engine.zoomBy(delta)
    fun resetBearing() = engine.resetBearing()
    fun cycleFollowMode() = engine.cycleFollowMode()

    fun selectPlace(place: PlaceDetails?, expand: Boolean = false) {
        _uiState.update {
            it.copy(
                selectedPlace = place,
                isPlaceSheetExpanded = expand,
                isSearchOpen = false,
                activeTab = if (place != null) AppTab.MAP else it.activeTab,
            )
        }
        if (place != null) {
            engine.moveCamera(place.location, zoom = maxOf(14.6f, _uiState.value.camera.zoom))
        }
    }

    fun setPlaceSheetExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isPlaceSheetExpanded = expanded) }
    }

    fun onMapLongPress(point: GeoPoint) {
        val place = engine.reverseGeocode(point)
        selectPlace(place, expand = false)
    }

    fun openSearch() {
        _uiState.update { it.copy(isSearchOpen = true, activeTab = AppTab.MAP) }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false) }
    }

    fun updateSearchQuery(query: String) {
        val results = engine.search(query)
        _uiState.update {
            it.copy(
                searchQuery = query,
                selectedCategory = null,
                searchResults = results,
            )
        }
    }

    fun submitSearch(query: String) {
        engine.recordSearchHistory(query)
        val results = engine.search(query)
        _uiState.update { it.copy(searchQuery = query, searchResults = results) }
        if (results.size == 1 && engine.parseCoordinates(query) != null) {
            selectPlace(results.first(), expand = false)
        }
    }

    fun selectCategory(category: PlaceCategory?) {
        val results = if (category == null) engine.places.value else engine.searchByCategory(category)
        _uiState.update {
            it.copy(
                selectedCategory = category,
                searchQuery = category?.label ?: "",
                searchResults = results,
            )
        }
    }

    fun planRouteTo(place: PlaceDetails) {
        val origin = _uiState.value.routeOrigin ?: defaultMyLocationPlace()
        val route = engine.buildRoute(origin, place, _uiState.value.travelMode, _uiState.value.routeStops, _uiState.value.avoidance)
        _uiState.update {
            it.copy(
                routeOrigin = origin,
                routeDestination = place,
                currentRoute = route,
                selectedPlace = null,
                isSearchOpen = false,
                activeTab = AppTab.ROUTE,
            )
        }
    }

    fun planRouteFrom(place: PlaceDetails) {
        val dest = _uiState.value.routeDestination ?: _uiState.value.places.firstOrNull { it.id != place.id }
        val route = dest?.let { engine.buildRoute(place, it, _uiState.value.travelMode, _uiState.value.routeStops, _uiState.value.avoidance) }
        _uiState.update {
            it.copy(
                routeOrigin = place,
                routeDestination = dest,
                currentRoute = route,
                selectedPlace = null,
                isSearchOpen = false,
                activeTab = AppTab.ROUTE,
            )
        }
    }

    fun addRouteStop(place: PlaceDetails) {
        val newStops = _uiState.value.routeStops + place
        val state = _uiState.value
        val route = if (state.routeOrigin != null && state.routeDestination != null) {
            engine.buildRoute(state.routeOrigin, state.routeDestination, state.travelMode, newStops, state.avoidance)
        } else null
        _uiState.update {
            it.copy(routeStops = newStops, currentRoute = route, selectedPlace = null, activeTab = AppTab.ROUTE)
        }
        showMessage("Добавлена остановка: ${place.name}")
    }

    fun removeRouteStop(index: Int) {
        val state = _uiState.value
        val newStops = state.routeStops.toMutableList().apply { if (index in indices) removeAt(index) }
        val route = if (state.routeOrigin != null && state.routeDestination != null) {
            engine.buildRoute(state.routeOrigin, state.routeDestination, state.travelMode, newStops, state.avoidance)
        } else null
        _uiState.update { it.copy(routeStops = newStops, currentRoute = route) }
    }

    fun swapRoutePoints() {
        val state = _uiState.value
        val origin = state.routeDestination ?: return
        val dest = state.routeOrigin ?: return
        val route = engine.buildRoute(origin, dest, state.travelMode, state.routeStops.reversed(), state.avoidance)
        _uiState.update { it.copy(routeOrigin = origin, routeDestination = dest, routeStops = state.routeStops.reversed(), currentRoute = route) }
    }

    fun setTravelMode(mode: TravelMode) {
        val state = _uiState.value
        val route = if (state.routeOrigin != null && state.routeDestination != null) {
            engine.buildRoute(state.routeOrigin, state.routeDestination, mode, state.routeStops, state.avoidance)
        } else null
        _uiState.update { it.copy(travelMode = mode, currentRoute = route) }
    }

    fun updateAvoidance(transform: (RouteAvoidanceOptions) -> RouteAvoidanceOptions) {
        val state = _uiState.value
        val next = transform(state.avoidance)
        val route = if (state.routeOrigin != null && state.routeDestination != null) {
            engine.buildRoute(state.routeOrigin, state.routeDestination, state.travelMode, state.routeStops, next)
        } else null
        _uiState.update { it.copy(avoidance = next, currentRoute = route) }
    }

    fun startNavigation() {
        val route = _uiState.value.currentRoute ?: return
        _uiState.update {
            it.copy(
                isNavigating = true,
                navStepIndex = 0,
                activeTab = AppTab.MAP,
                currentSpeedKmh = when (route.mode) {
                    TravelMode.CAR -> 46
                    TravelMode.BIKE -> 18
                    TravelMode.WALK -> 5
                    TravelMode.TRANSIT -> 28
                },
            )
        }
        engine.moveCamera(route.origin.location, zoom = 16.0f)
    }

    fun stopNavigation() {
        _uiState.update { it.copy(isNavigating = false, navStepIndex = 0) }
    }

    fun nextNavStep() {
        val route = _uiState.value.currentRoute ?: return
        val next = (_uiState.value.navStepIndex + 1).coerceAtMost(route.steps.lastIndex)
        _uiState.update { it.copy(navStepIndex = next) }
        engine.moveCamera(route.steps[next].point, zoom = 16.0f)
    }

    fun toggleVoiceMute() {
        _uiState.update { it.copy(isVoiceMuted = !it.isVoiceMuted) }
    }

    fun focusPoint(point: GeoPoint) {
        _uiState.update { it.copy(activeTab = AppTab.MAP) }
        engine.moveCamera(point, zoom = 16.0f)
    }

    fun toggleBookmark(placeId: String) {
        engine.toggleBookmark(placeId)
        val saved = engine.isBookmarked(placeId)
        showMessage(if (saved) "Сохранено в Избранное" else "Удалено из Избранного")
    }

    fun isBookmarked(placeId: String): Boolean = engine.isBookmarked(placeId)
    fun createFolder(name: String, colorHex: Long) = engine.createFolder(name, colorHex)
    fun toggleFolderVisibility(folderId: String) = engine.toggleFolderVisibility(folderId)
    fun deleteFolder(folderId: String) = engine.deleteFolder(folderId)

    fun toggleTrackRecording() = engine.toggleTrackRecording()
    fun saveCurrentTrack(name: String) {
        engine.saveCurrentTrack(name)
        showMessage("Трек сохранён в GPX")
    }

    fun downloadOrUpdateRegion(regionId: String) {
        viewModelScope.launch { engine.downloadOrUpdateRegion(regionId) }
    }

    fun updateAllRegions() {
        viewModelScope.launch { engine.updateAllRegions() }
    }

    fun deleteRegion(regionId: String) = engine.deleteRegion(regionId)

    fun openOsmEditor(place: PlaceDetails) {
        _uiState.update { it.copy(editingOsmPlace = place) }
    }

    fun closeOsmEditor() {
        _uiState.update { it.copy(editingOsmPlace = null) }
    }

    fun submitOsmEdit(draft: OsmPlaceDraft) {
        engine.submitOsmEdit(draft)
        _uiState.update { it.copy(editingOsmPlace = null) }
        showMessage("Изменения сохранены локально (готово к отправке в OSM)")
    }

    fun updateSettings(transform: (MoltenSettingsState) -> MoltenSettingsState) {
        _uiState.update { it.copy(settings = transform(it.settings)) }
    }

    fun cycleThemeMode() {
        updateSettings {
            val next = when (it.darkThemeMode) {
                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.SYSTEM
            }
            it.copy(darkThemeMode = next)
        }
    }

    fun cycleCoordFormat() {
        updateSettings {
            val next = when (it.coordFormat) {
                CoordFormat.DD -> CoordFormat.DMS
                CoordFormat.DMS -> CoordFormat.UTM
                CoordFormat.UTM -> CoordFormat.DD
            }
            it.copy(coordFormat = next)
        }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun defaultMyLocationPlace(): PlaceDetails = PlaceDetails(
        id = "my_location",
        name = "Моё местоположение",
        category = "GPS",
        categoryTag = PlaceCategory.SIGHTS,
        address = "54.78260, 32.04530",
        location = GeoPoint(54.7826, 32.0453),
        distanceMeters = 0,
        elevationMeters = 215,
        isEditableOsm = false,
    )
}
