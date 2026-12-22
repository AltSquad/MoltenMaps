package app.altsquad.moltenmaps.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class GeoPoint(
    val lat: Double,
    val lon: Double,
)

enum class MapLayer(val title: String) {
    DEFAULT("Стандартная"),
    OUTDOOR("Природа"),
    SUBWAY("Метро"),
    ISOLINES("Рельеф"),
}

enum class LocationFollowMode {
    NOT_FOLLOW,
    FOLLOW,
    FOLLOW_AND_ROTATE,
    SEARCHING,
}

enum class CoordFormat(val label: String) {
    DD("DD"),
    DMS("DMS"),
    UTM("UTM"),
}

enum class TravelMode(val label: String, val speedKmh: Double) {
    CAR("Авто", 48.0),
    WALK("Пешком", 4.8),
    BIKE("Вело", 17.5),
    TRANSIT("Транспорт", 24.0),
}

enum class PlaceCategory(val label: String, val query: String) {
    FOOD("Еда", "еда"),
    SHOP("Магазины", "магазин"),
    PHARMACY("Аптеки", "аптека"),
    FUEL("АЗС", "азс"),
    PARKING("Парковка", "парковка"),
    HOTEL("Отели", "отель"),
    SIGHTS("Места", "достопримечательность"),
    NATURE("Природа", "парк"),
    WATER("Вода", "вода"),
    TRANSIT("Метро", "метро"),
}

@Immutable
data class PlaceDetails(
    val id: String,
    val name: String,
    val category: String,
    val categoryTag: PlaceCategory,
    val address: String,
    val location: GeoPoint,
    val distanceMeters: Int,
    val openingHours: String? = null,
    val isOpenNow: Boolean = true,
    val phone: String? = null,
    val website: String? = null,
    val elevationMeters: Int? = null,
    val description: String? = null,
    val amenities: List<String> = emptyList(),
    val rating: Float? = null,
    val lastChecked: String? = null,
    val isEditableOsm: Boolean = true,
    val branchName: String? = null,
)

@Immutable
data class RouteStep(
    val instruction: String,
    val streetName: String,
    val distanceMeters: Int,
    val point: GeoPoint,
    val turnType: TurnType,
)

enum class TurnType {
    STRAIGHT,
    LEFT,
    RIGHT,
    SHARP_LEFT,
    SHARP_RIGHT,
    UTURN,
    ARRIVE,
}

@Immutable
data class RouteAvoidanceOptions(
    val avoidTolls: Boolean = false,
    val avoidUnpaved: Boolean = false,
    val avoidStairs: Boolean = false,
    val avoidFerries: Boolean = false,
    val avoidMotorways: Boolean = false,
)

@Immutable
data class RouteSummary(
    val mode: TravelMode,
    val origin: PlaceDetails,
    val destination: PlaceDetails,
    val stops: List<PlaceDetails> = emptyList(),
    val distanceMeters: Int,
    val durationMinutes: Int,
    val ascentMeters: Int,
    val descentMeters: Int,
    val polyline: List<GeoPoint>,
    val elevationProfile: List<Float>,
    val steps: List<RouteStep>,
    val etaLabel: String,
)

@Immutable
data class BookmarkFolder(
    val id: String,
    val name: String,
    val colorHex: Long,
    val isVisibleOnMap: Boolean = true,
    val placeIds: List<String> = emptyList(),
    val trackNames: List<String> = emptyList(),
)

@Immutable
data class RecordedTrack(
    val id: String,
    val name: String,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val ascentMeters: Int,
    val format: String = "GPX",
)

@Immutable
data class OfflineRegion(
    val id: String,
    val name: String,
    val country: String,
    val sizeMb: Int,
    val isDownloaded: Boolean,
    val hasUpdate: Boolean = false,
    val lastUpdated: String? = null,
    val downloadProgress: Float? = null,
)

@Immutable
data class OsmPlaceDraft(
    val placeId: String?,
    val name: String,
    val category: String,
    val openingHours: String,
    val phone: String,
    val website: String,
    val hasWifi: Boolean,
    val wheelchairAccessible: Boolean,
)

@Immutable
data class MapCameraState(
    val center: GeoPoint = GeoPoint(54.7826, 32.0453),
    val zoom: Float = 13.5f,
    val bearing: Float = 0f,
    val tilt: Float = 0f,
)

@Immutable
data class MapViewportInsets(
    val leftPx: Int = 0,
    val topPx: Int = 0,
    val rightPx: Int = 0,
    val bottomPx: Int = 0,
)

@Immutable
data class MoltenSettingsState(
    val darkThemeMode: ThemeMode = ThemeMode.SYSTEM,
    val monetEnabled: Boolean = true,
    val amoledMode: Boolean = false,
    val largeMapLabels: Boolean = false,
    val show3dBuildings: Boolean = true,
    val useMetricUnits: Boolean = true,
    val voiceGuidanceEnabled: Boolean = true,
    val speakStreetNames: Boolean = true,
    val autoReroute: Boolean = true,
    val showSpeedLimit: Boolean = true,
    val keepScreenOnNav: Boolean = true,
    val autoUpdateMapsWifi: Boolean = true,
    val autoLocalBackups: Boolean = true,
    val customMapServer: String = "",
    val storageLabel: String = "Внутренняя память",
    val coordFormat: CoordFormat = CoordFormat.DD,
)

enum class ThemeMode(val label: String) {
    SYSTEM("Как в системе"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
}
