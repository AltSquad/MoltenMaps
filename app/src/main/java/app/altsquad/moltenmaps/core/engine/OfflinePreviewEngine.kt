package app.altsquad.moltenmaps.core.engine

import app.altsquad.moltenmaps.core.model.BookmarkFolder
import app.altsquad.moltenmaps.core.model.GeoPoint
import app.altsquad.moltenmaps.core.model.LocationFollowMode
import app.altsquad.moltenmaps.core.model.MapCameraState
import app.altsquad.moltenmaps.core.model.MapLayer
import app.altsquad.moltenmaps.core.model.MapViewportInsets
import app.altsquad.moltenmaps.core.model.OfflineRegion
import app.altsquad.moltenmaps.core.model.OsmPlaceDraft
import app.altsquad.moltenmaps.core.model.PlaceCategory
import app.altsquad.moltenmaps.core.model.PlaceDetails
import app.altsquad.moltenmaps.core.model.RecordedTrack
import app.altsquad.moltenmaps.core.model.RouteAvoidanceOptions
import app.altsquad.moltenmaps.core.model.RouteStep
import app.altsquad.moltenmaps.core.model.RouteSummary
import app.altsquad.moltenmaps.core.model.TravelMode
import app.altsquad.moltenmaps.core.model.TurnType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Self-contained offline preview engine for running, exploring, and iterating on
 * the MoltenMaps MD3 Expressive UI without native NDK/C++ CoMaps builds.
 */
class OfflinePreviewEngine : MoltenMapsEngine {

    private val _cameraState = MutableStateFlow(MapCameraState())
    override val cameraState: StateFlow<MapCameraState> = _cameraState.asStateFlow()

    private val _activeLayers = MutableStateFlow(setOf(MapLayer.DEFAULT, MapLayer.ISOLINES))
    override val activeLayers: StateFlow<Set<MapLayer>> = _activeLayers.asStateFlow()

    private val _followMode = MutableStateFlow(LocationFollowMode.FOLLOW)
    override val followMode: StateFlow<LocationFollowMode> = _followMode.asStateFlow()

    private val _places = MutableStateFlow(initialPlaces())
    override val places: StateFlow<List<PlaceDetails>> = _places.asStateFlow()

    private val _bookmarkFolders = MutableStateFlow(
        listOf(
            BookmarkFolder("fav", "Избранное", 0xFFE37400, true, listOf("p1", "p4")),
            BookmarkFolder("hike", "Прогулки и парки", 0xFF1E8E3E, true, listOf("p2", "p7")),
            BookmarkFolder("trips", "Поездки", 0xFF1A73E8, false, listOf("p5"), listOf("Вечерняя петля")),
        )
    )
    override val bookmarkFolders: StateFlow<List<BookmarkFolder>> = _bookmarkFolders.asStateFlow()

    private val _recordedTracks = MutableStateFlow(
        listOf(
            RecordedTrack("t1", "Вечерняя петля", 5420, 2860, 84, "GPX"),
            RecordedTrack("t2", "По набережной", 3180, 1940, 28, "KML"),
        )
    )
    override val recordedTracks: StateFlow<List<RecordedTrack>> = _recordedTracks.asStateFlow()

    private val _offlineRegions = MutableStateFlow(
        listOf(
            OfflineRegion("smolensk", "Смоленская область", "Россия", 86, isDownloaded = true, hasUpdate = true, lastUpdated = "14 ноя 2026"),
            OfflineRegion("moscow", "Москва и область", "Россия", 412, isDownloaded = true, hasUpdate = false, lastUpdated = "07 дек 2026"),
            OfflineRegion("spb", "Санкт-Петербург", "Россия", 248, isDownloaded = false),
            OfflineRegion("kaluga", "Калужская область", "Россия", 74, isDownloaded = false),
            OfflineRegion("minsk", "Минская область", "Беларусь", 128, isDownloaded = false),
            OfflineRegion("vitebsk", "Витебская область", "Беларусь", 69, isDownloaded = false),
        )
    )
    override val offlineRegions: StateFlow<List<OfflineRegion>> = _offlineRegions.asStateFlow()

    private val _searchHistory = MutableStateFlow(
        listOf("Кофейня", "Аптека", "Лопатинский сад", "54.7826, 32.0453")
    )
    override val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private val _isRecordingTrack = MutableStateFlow(false)
    override val isRecordingTrack: StateFlow<Boolean> = _isRecordingTrack.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    override val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private val _recordingDistanceMeters = MutableStateFlow(0)
    override val recordingDistanceMeters: StateFlow<Int> = _recordingDistanceMeters.asStateFlow()

    override fun moveCamera(center: GeoPoint, zoom: Float?, bearing: Float?) {
        _cameraState.update { current ->
            current.copy(
                center = center,
                zoom = (zoom ?: current.zoom).coerceIn(10f, 18.5f),
                bearing = bearing ?: current.bearing,
            )
        }
    }

    override fun panBy(deltaLat: Double, deltaLon: Double) {
        _cameraState.update { current ->
            current.copy(
                center = GeoPoint(
                    lat = (current.center.lat + deltaLat).coerceIn(54.70, 54.86),
                    lon = (current.center.lon + deltaLon).coerceIn(31.94, 32.16),
                )
            )
        }
        if (_followMode.value == LocationFollowMode.FOLLOW || _followMode.value == LocationFollowMode.FOLLOW_AND_ROTATE) {
            _followMode.value = LocationFollowMode.NOT_FOLLOW
        }
    }

    override fun zoomBy(delta: Float) {
        _cameraState.update { it.copy(zoom = (it.zoom + delta).coerceIn(10f, 18.5f)) }
    }

    override fun resetBearing() {
        _cameraState.update { it.copy(bearing = 0f) }
    }

    override fun cycleFollowMode() {
        _followMode.value = when (_followMode.value) {
            LocationFollowMode.NOT_FOLLOW -> {
                moveCamera(GeoPoint(54.7826, 32.0453), zoom = max(14.5f, _cameraState.value.zoom))
                LocationFollowMode.FOLLOW
            }
            LocationFollowMode.FOLLOW -> LocationFollowMode.FOLLOW_AND_ROTATE
            LocationFollowMode.FOLLOW_AND_ROTATE -> LocationFollowMode.NOT_FOLLOW
            LocationFollowMode.SEARCHING -> LocationFollowMode.FOLLOW
        }
    }

    override fun setVisibleInsets(insets: MapViewportInsets) {
        // Real CoMapsSdkEngine forwards this to Framework.nativeSetVisibleRect & MapController offsets.
    }

    override fun toggleLayer(layer: MapLayer) {
        _activeLayers.update { current ->
            if (layer == MapLayer.DEFAULT) {
                current - MapLayer.OUTDOOR + MapLayer.DEFAULT
            } else if (layer == MapLayer.OUTDOOR) {
                if (MapLayer.OUTDOOR in current) current - MapLayer.OUTDOOR + MapLayer.DEFAULT
                else current - MapLayer.DEFAULT + MapLayer.OUTDOOR
            } else {
                if (layer in current) current - layer else current + layer
            }
        }
    }

    override fun search(query: String): List<PlaceDetails> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return _places.value
        val coords = parseCoordinates(trimmed)
        if (coords != null) {
            return listOf(reverseGeocode(coords))
        }
        val lower = trimmed.lowercase()
        return _places.value.filter {
            it.name.lowercase().contains(lower) ||
                it.category.lowercase().contains(lower) ||
                it.address.lowercase().contains(lower) ||
                it.categoryTag.label.lowercase().contains(lower) ||
                (lower == "?reviews" && it.rating != null)
        }.sortedBy { it.distanceMeters }
    }

    override fun searchByCategory(category: PlaceCategory): List<PlaceDetails> {
        return _places.value.filter { it.categoryTag == category }.sortedBy { it.distanceMeters }
    }

    override fun parseCoordinates(input: String): GeoPoint? {
        val ddRegex = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*[,;\s]\s*(-?\d+(?:\.\d+)?)\s*$""")
        ddRegex.matchEntire(input)?.let { m ->
            val lat = m.groupValues[1].toDoubleOrNull() ?: return null
            val lon = m.groupValues[2].toDoubleOrNull() ?: return null
            if (lat in -90.0..90.0 && lon in -180.0..180.0) return GeoPoint(lat, lon)
        }
        return null
    }

    override fun recordSearchHistory(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        _searchHistory.update { listOf(cleaned) + it.filterNot { item -> item.equals(cleaned, true) }.take(7) }
    }

    override fun reverseGeocode(point: GeoPoint): PlaceDetails {
        val nearest = _places.value.minByOrNull { haversineMeters(point, it.location) }
        if (nearest != null && haversineMeters(point, nearest.location) < 90) {
            return nearest
        }
        return PlaceDetails(
            id = "pin_${(point.lat * 10000).roundToInt()}_${(point.lon * 10000).roundToInt()}",
            name = "Точка на карте",
            category = "Выбранные координаты",
            categoryTag = PlaceCategory.SIGHTS,
            address = "${"%.5f".format(point.lat)}, ${"%.5f".format(point.lon)}",
            location = point,
            distanceMeters = haversineMeters(GeoPoint(54.7826, 32.0453), point),
            elevationMeters = 214,
            description = "Произвольная точка, выбранная на оффлайн-карте.",
            isEditableOsm = false,
        )
    }

    override fun buildRoute(
        origin: PlaceDetails,
        destination: PlaceDetails,
        mode: TravelMode,
        stops: List<PlaceDetails>,
        avoidance: RouteAvoidanceOptions,
    ): RouteSummary {
        val chain = listOf(origin) + stops + listOf(destination)
        val polyline = mutableListOf<GeoPoint>()
        var totalMeters = 0.0
        for (i in 0 until chain.lastIndex) {
            val a = chain[i].location
            val b = chain[i + 1].location
            val segDist = max(180.0, haversineMeters(a, b) * (if (avoidance.avoidTolls) 1.18 else 1.12))
            totalMeters += segDist
            val mid1 = GeoPoint(a.lat + (b.lat - a.lat) * 0.35 + 0.0014, a.lon + (b.lon - a.lon) * 0.25)
            val mid2 = GeoPoint(a.lat + (b.lat - a.lat) * 0.72, a.lon + (b.lon - a.lon) * 0.78 - 0.0012)
            if (polyline.isEmpty()) polyline.add(a)
            polyline.add(mid1)
            polyline.add(mid2)
            polyline.add(b)
        }
        val distInt = totalMeters.roundToInt()
        val durationMin = max(1, ((distInt / 1000.0) / mode.speedKmh * 60.0).roundToInt())
        val eta = LocalTime.now().plusMinutes(durationMin.toLong()).format(DateTimeFormatter.ofPattern("HH:mm"))
        val ascent = if (mode == TravelMode.WALK || mode == TravelMode.BIKE) 34 + distInt / 90 else 18
        val descent = if (mode == TravelMode.WALK || mode == TravelMode.BIKE) 22 + distInt / 110 else 15
        val elevation = listOf(0.32f, 0.45f, 0.42f, 0.58f, 0.74f, 0.66f, 0.80f, 0.62f, 0.48f, 0.55f)
        val steps = listOf(
            RouteStep("Двигайтесь прямо", "ул. Ленина", (distInt * 0.28).roundToInt(), polyline.first(), TurnType.STRAIGHT),
            RouteStep("Поверните направо", "ул. Большая Советская", (distInt * 0.34).roundToInt(), polyline[polyline.size / 2], TurnType.RIGHT),
            RouteStep("Поверните налево", "ул. Дзержинского", (distInt * 0.26).roundToInt(), polyline[(polyline.size * 2) / 3], TurnType.LEFT),
            RouteStep("Вы прибыли", destination.name, (distInt * 0.12).roundToInt(), polyline.last(), TurnType.ARRIVE),
        )
        return RouteSummary(
            mode = mode,
            origin = origin,
            destination = destination,
            stops = stops,
            distanceMeters = distInt,
            durationMinutes = durationMin,
            ascentMeters = ascent,
            descentMeters = descent,
            polyline = polyline,
            elevationProfile = elevation,
            steps = steps,
            etaLabel = eta,
        )
    }

    override fun toggleBookmark(placeId: String, folderId: String?) {
        val targetId = folderId ?: _bookmarkFolders.value.firstOrNull()?.id ?: return
        _bookmarkFolders.update { folders ->
            folders.map { folder ->
                if (folder.id == targetId) {
                    val updated = if (placeId in folder.placeIds) folder.placeIds - placeId else folder.placeIds + placeId
                    folder.copy(placeIds = updated)
                } else folder
            }
        }
    }

    override fun isBookmarked(placeId: String): Boolean {
        return _bookmarkFolders.value.any { placeId in it.placeIds }
    }

    override fun createFolder(name: String, colorHex: Long) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        _bookmarkFolders.update {
            it + BookmarkFolder("folder_${System.currentTimeMillis()}", cleaned, colorHex, true)
        }
    }

    override fun toggleFolderVisibility(folderId: String) {
        _bookmarkFolders.update { list ->
            list.map { if (it.id == folderId) it.copy(isVisibleOnMap = !it.isVisibleOnMap) else it }
        }
    }

    override fun deleteFolder(folderId: String) {
        _bookmarkFolders.update { list -> list.filterNot { it.id == folderId } }
    }

    override fun toggleTrackRecording() {
        val next = !_isRecordingTrack.value
        _isRecordingTrack.value = next
        if (next) {
            _recordingSeconds.value = 12
            _recordingDistanceMeters.value = 140
        }
    }

    override fun saveCurrentTrack(name: String) {
        val cleaned = name.trim().ifEmpty { "Новый трек" }
        val newTrack = RecordedTrack(
            id = "t_${System.currentTimeMillis()}",
            name = cleaned,
            distanceMeters = max(120, _recordingDistanceMeters.value),
            durationSeconds = max(30, _recordingSeconds.value),
            ascentMeters = 18,
            format = "GPX",
        )
        _recordedTracks.update { listOf(newTrack) + it }
        _isRecordingTrack.value = false
        _recordingSeconds.value = 0
        _recordingDistanceMeters.value = 0
    }

    override suspend fun downloadOrUpdateRegion(regionId: String) {
        for (step in 1..10) {
            val progress = step / 10f
            _offlineRegions.update { list ->
                list.map { if (it.id == regionId) it.copy(downloadProgress = progress) else it }
            }
            delay(140)
        }
        _offlineRegions.update { list ->
            list.map {
                if (it.id == regionId) {
                    it.copy(
                        isDownloaded = true,
                        hasUpdate = false,
                        downloadProgress = null,
                        lastUpdated = "22 дек 2026",
                    )
                } else it
            }
        }
    }

    override suspend fun updateAllRegions() {
        val pending = _offlineRegions.value.filter { it.isDownloaded && it.hasUpdate }.map { it.id }
        for (id in pending) downloadOrUpdateRegion(id)
    }

    override fun deleteRegion(regionId: String) {
        _offlineRegions.update { list ->
            list.map {
                if (it.id == regionId) it.copy(isDownloaded = false, hasUpdate = false, lastUpdated = null, downloadProgress = null) else it
            }
        }
    }

    override fun submitOsmEdit(draft: OsmPlaceDraft) {
        val id = draft.placeId ?: return
        _places.update { list ->
            list.map { place ->
                if (place.id == id) {
                    val amenities = buildList {
                        addAll(place.amenities.filterNot { it == "Wi-Fi" || it == "Доступная среда" })
                        if (draft.hasWifi) add("Wi-Fi")
                        if (draft.wheelchairAccessible) add("Доступная среда")
                    }
                    place.copy(
                        name = draft.name.ifBlank { place.name },
                        category = draft.category.ifBlank { place.category },
                        openingHours = draft.openingHours.ifBlank { place.openingHours },
                        phone = draft.phone.ifBlank { place.phone },
                        website = draft.website.ifBlank { place.website },
                        amenities = amenities,
                        lastChecked = "22 дек 2026",
                    )
                } else place
            }
        }
    }

    private fun haversineMeters(a: GeoPoint, b: GeoPoint): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val sinLat = sin(dLat / 2)
        val sinLon = sin(dLon / 2)
        val h = sinLat * sinLat + cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLon * sinLon
        return (2 * r * atan2(sqrt(h), sqrt(1 - h))).roundToInt()
    }

    private fun initialPlaces(): List<PlaceDetails> = listOf(
        PlaceDetails(
            id = "p1",
            name = "Кофейня Зерно",
            category = "Кофейня",
            categoryTag = PlaceCategory.FOOD,
            address = "ул. Ленина, 12",
            location = GeoPoint(54.7834, 32.0472),
            distanceMeters = 240,
            openingHours = "08:00–22:00",
            phone = "+7 4812 55-01-24",
            website = "https://example.org/zerno",
            elevationMeters = 219,
            description = "Спешелти кофе, выпечка и спокойный зал с розетками.",
            amenities = listOf("Wi-Fi", "Оплата картой", "Веган-опции", "Доступная среда"),
            rating = 4.8f,
            lastChecked = "12 дек 2026",
        ),
        PlaceDetails(
            id = "p2",
            name = "Лопатинский сад",
            category = "Парк",
            categoryTag = PlaceCategory.NATURE,
            address = "ул. Ленина, 2А",
            location = GeoPoint(54.7798, 32.0419),
            distanceMeters = 480,
            openingHours = "Круглосуточно",
            elevationMeters = 212,
            description = "Центральный городской парк с прудами, крепостным валом и прогулочными тропами.",
            amenities = listOf("Тропы", "Скамейки", "Питьевая вода", "Доступная среда"),
            rating = 4.9f,
            lastChecked = "04 дек 2026",
        ),
        PlaceDetails(
            id = "p3",
            name = "Аптека Здоровье",
            category = "Аптека",
            categoryTag = PlaceCategory.PHARMACY,
            address = "ул. Большая Советская, 28",
            location = GeoPoint(54.7852, 32.0504),
            distanceMeters = 520,
            openingHours = "08:00–23:00",
            phone = "+7 4812 40-18-90",
            amenities = listOf("Оплата картой", "Доступная среда"),
            rating = 4.4f,
            lastChecked = "29 ноя 2026",
        ),
        PlaceDetails(
            id = "p4",
            name = "Успенский собор",
            category = "Достопримечательность",
            categoryTag = PlaceCategory.SIGHTS,
            address = "Соборная гора, 5",
            location = GeoPoint(54.7890, 32.0539),
            distanceMeters = 910,
            openingHours = "07:00–20:00",
            elevationMeters = 248,
            description = "Знаменитый собор на возвышенности со смотровой площадкой на город.",
            amenities = listOf("Смотровая", "Бесплатный вход"),
            rating = 4.9f,
            lastChecked = "18 дек 2026",
        ),
        PlaceDetails(
            id = "p5",
            name = "Гостиница Центральная",
            category = "Отель",
            categoryTag = PlaceCategory.HOTEL,
            address = "пл. Ленина, 2",
            location = GeoPoint(54.7819, 32.0442),
            distanceMeters = 310,
            openingHours = "Круглосуточно",
            phone = "+7 4812 38-36-04",
            amenities = listOf("Wi-Fi", "Парковка", "Лифт"),
            rating = 4.3f,
            lastChecked = "21 ноя 2026",
        ),
        PlaceDetails(
            id = "p6",
            name = "АЗС + EV Северная",
            category = "АЗС и зарядка EV",
            categoryTag = PlaceCategory.FUEL,
            address = "пр-т Гагарина, 18",
            location = GeoPoint(54.7745, 32.0528),
            distanceMeters = 1040,
            openingHours = "Круглосуточно",
            amenities = listOf("Type 2", "CCS2", "Оплата картой", "Туалет"),
            rating = 4.5f,
            lastChecked = "10 дек 2026",
        ),
        PlaceDetails(
            id = "p7",
            name = "Родник в Реадовке",
            category = "Питьевая вода",
            categoryTag = PlaceCategory.WATER,
            address = "Реадовский парк",
            location = GeoPoint(54.7712, 32.0285),
            distanceMeters = 1750,
            openingHours = "Круглосуточно",
            elevationMeters = 196,
            description = "Благоустроенный источник с удобным подходом и велопарковкой.",
            amenities = listOf("Питьевая вода", "Велопарковка"),
            rating = 4.7f,
            lastChecked = "02 дек 2026",
        ),
        PlaceDetails(
            id = "p8",
            name = "Городская парковка",
            category = "Парковка",
            categoryTag = PlaceCategory.PARKING,
            address = "ул. Дзержинского, 9",
            location = GeoPoint(54.7784, 32.0488),
            distanceMeters = 640,
            openingHours = "Круглосуточно",
            amenities = listOf("Бесплатно 1 час", "Доступная среда"),
            rating = 4.1f,
            lastChecked = "19 ноя 2026",
        ),
    )
}
