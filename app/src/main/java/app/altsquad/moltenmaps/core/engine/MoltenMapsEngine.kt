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
import app.altsquad.moltenmaps.core.model.RouteSummary
import app.altsquad.moltenmaps.core.model.TravelMode
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean-room engine contract mirroring CoMaps/Organic Maps SDK capabilities
 * without importing or depending on app.organicmaps.sdk.* inside UI modules.
 *
 * Swap [OfflinePreviewEngine] for a future CoMapsSdkEngine adapter wrapping
 * OrganicMaps, Framework, MapController, SearchEngine, RoutingController,
 * BookmarkManager, TrackRecorder, MapManager, and Editor.
 */
interface MoltenMapsEngine {
    val cameraState: StateFlow<MapCameraState>
    val activeLayers: StateFlow<Set<MapLayer>>
    val followMode: StateFlow<LocationFollowMode>
    val places: StateFlow<List<PlaceDetails>>
    val bookmarkFolders: StateFlow<List<BookmarkFolder>>
    val recordedTracks: StateFlow<List<RecordedTrack>>
    val offlineRegions: StateFlow<List<OfflineRegion>>
    val searchHistory: StateFlow<List<String>>
    val isRecordingTrack: StateFlow<Boolean>
    val recordingSeconds: StateFlow<Int>
    val recordingDistanceMeters: StateFlow<Int>

    fun moveCamera(center: GeoPoint, zoom: Float? = null, bearing: Float? = null)
    fun panBy(deltaLat: Double, deltaLon: Double)
    fun zoomBy(delta: Float)
    fun resetBearing()
    fun cycleFollowMode()
    fun setVisibleInsets(insets: MapViewportInsets)
    fun toggleLayer(layer: MapLayer)

    fun search(query: String): List<PlaceDetails>
    fun searchByCategory(category: PlaceCategory): List<PlaceDetails>
    fun parseCoordinates(input: String): GeoPoint?
    fun recordSearchHistory(query: String)
    fun reverseGeocode(point: GeoPoint): PlaceDetails

    fun buildRoute(
        origin: PlaceDetails,
        destination: PlaceDetails,
        mode: TravelMode,
        stops: List<PlaceDetails>,
        avoidance: RouteAvoidanceOptions,
    ): RouteSummary

    fun toggleBookmark(placeId: String, folderId: String? = null)
    fun isBookmarked(placeId: String): Boolean
    fun createFolder(name: String, colorHex: Long)
    fun toggleFolderVisibility(folderId: String)
    fun deleteFolder(folderId: String)

    fun toggleTrackRecording()
    fun saveCurrentTrack(name: String)

    suspend fun downloadOrUpdateRegion(regionId: String)
    suspend fun updateAllRegions()
    fun deleteRegion(regionId: String)

    fun submitOsmEdit(draft: OsmPlaceDraft)
}
