package com.mymock.app.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mymock.app.core.CoordinateParser
import com.mymock.app.core.MockEnvironmentChecker
import com.mymock.app.data.local.PreferencesStore
import com.mymock.app.data.remote.AppReleaseInfo
import com.mymock.app.data.remote.UpdateCheckResult
import com.mymock.app.data.remote.UpdateChecker
import com.mymock.app.data.repository.LocationRepository
import com.mymock.app.domain.model.GeoPointModel
import com.mymock.app.domain.model.MapStyle
import com.mymock.app.domain.model.MockEnvironmentStatus
import com.mymock.app.domain.model.MockHistoryItem
import com.mymock.app.domain.model.MockSessionState
import com.mymock.app.domain.model.SavedLocation
import com.mymock.app.domain.model.SearchResult
import com.mymock.app.service.MockLocationService
import com.mymock.app.service.MockStateHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MapCameraCommand(
    val latitude: Double,
    val longitude: Double,
    val zoom: Double = 16.0,
    val nonce: Long = System.nanoTime()
)

data class MapUiState(
    val selectedLat: Double = PreferencesStore.DEFAULT_LAT,
    val selectedLng: Double = PreferencesStore.DEFAULT_LNG,
    val selectedLabel: String = "Monas, Jakarta",
    val selectedAddress: String = "Geser peta atau cari nama tempat",
    val isResolvingAddress: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val cameraCommand: MapCameraCommand? = null
)

data class UpdateUiState(
    val isChecking: Boolean = false,
    val availableRelease: AppReleaseInfo? = null,
    val showDialog: Boolean = false,
    val statusMessage: String? = null
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val repository: LocationRepository,
    private val mockStateHolder: MockStateHolder,
    private val environmentChecker: MockEnvironmentChecker,
    private val updateChecker: UpdateChecker
) : ViewModel() {

    private val _mapState = MutableStateFlow(MapUiState())
    val mapState: StateFlow<MapUiState> = _mapState.asStateFlow()

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    val mockSession: StateFlow<MockSessionState> = mockStateHolder.state

    private val _envStatus = MutableStateFlow(environmentChecker.checkStatus())
    val envStatus: StateFlow<MockEnvironmentStatus> = _envStatus.asStateFlow()

    private val _showSetupSheet = MutableStateFlow(false)
    val showSetupSheet: StateFlow<Boolean> = _showSetupSheet.asStateFlow()

    private val _pinnedFilter = MutableStateFlow("")
    val pinnedFilter: StateFlow<String> = _pinnedFilter.asStateFlow()

    private val _historyFilter = MutableStateFlow("")
    val historyFilter: StateFlow<String> = _historyFilter.asStateFlow()

    val savedLocations: StateFlow<List<SavedLocation>> = _pinnedFilter
        .debounce(150)
        .flatMapLatest { repository.observeSavedLocations(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mapStyle: StateFlow<MapStyle> = repository.mapStyle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MapStyle.MODE_2D)

    val historyItems: StateFlow<List<MockHistoryItem>> = _historyFilter
        .debounce(150)
        .flatMapLatest { repository.observeHistory(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private var searchJob: Job? = null
    private var reverseGeocodeJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = repository.lastPoint.first()
            _mapState.update {
                it.copy(
                    selectedLat = saved.latitude,
                    selectedLng = saved.longitude,
                    cameraCommand = MapCameraCommand(saved.latitude, saved.longitude, 15.5)
                )
            }
            resolveAddressDebounced(saved.latitude, saved.longitude, delayMs = 200)
        }
        // Cek pembaruan secara diam-diam saat aplikasi dibuka
        checkForUpdate(isManual = false)
    }

    fun checkForUpdate(isManual: Boolean) {
        if (_updateState.value.isChecking) return
        viewModelScope.launch {
            _updateState.update { it.copy(isChecking = true) }
            when (val result = updateChecker.checkForUpdate()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _updateState.value = UpdateUiState(
                        isChecking = false,
                        availableRelease = result.release,
                        showDialog = true,
                        statusMessage = "Tersedia pembaruan versi v${result.release.latestVersion}."
                    )
                }

                is UpdateCheckResult.UpToDate -> {
                    val msg = "Aplikasi sudah menggunakan versi terbaru (v${result.currentVersion})."
                    _updateState.value = UpdateUiState(
                        isChecking = false,
                        availableRelease = null,
                        showDialog = false,
                        statusMessage = msg
                    )
                    if (isManual) {
                        _messages.tryEmit(msg)
                    }
                }

                is UpdateCheckResult.Error -> {
                    _updateState.update {
                        it.copy(
                            isChecking = false,
                            statusMessage = if (isManual) result.message else it.statusMessage
                        )
                    }
                    if (isManual) {
                        _messages.tryEmit(result.message)
                    }
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        _updateState.update { it.copy(showDialog = false) }
    }

    fun selectMapStyle(style: MapStyle) {
        viewModelScope.launch {
            repository.saveMapStyle(style)
        }
    }

    fun refreshEnvironmentStatus() {
        _envStatus.value = environmentChecker.checkStatus()
    }

    fun openSetupSheet() {
        refreshEnvironmentStatus()
        _showSetupSheet.value = true
    }

    fun dismissSetupSheet() {
        _showSetupSheet.value = false
    }

    fun aboutPhoneIntent(): Intent = environmentChecker.buildAboutPhoneIntent()

    fun developerOptionsIntent(): Intent = environmentChecker.buildDeveloperOptionsIntent()

    fun onMapCenterChanged(latitude: Double, longitude: Double) {
        if (!CoordinateParser.isValid(latitude, longitude)) return
        _mapState.update {
            it.copy(
                selectedLat = latitude,
                selectedLng = longitude
            )
        }
        resolveAddressDebounced(latitude, longitude, delayMs = 650)
    }

    fun onSearchQueryChange(query: String) {
        _mapState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _mapState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(350)
            _mapState.update { it.copy(isSearching = true) }
            val results = repository.searchPlaces(query)
            _mapState.update { it.copy(searchResults = results, isSearching = false) }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _mapState.update {
            it.copy(searchQuery = "", searchResults = emptyList(), isSearching = false)
        }
    }

    fun selectSearchResult(result: SearchResult) {
        clearSearch()
        focusLocation(
            latitude = result.latitude,
            longitude = result.longitude,
            label = result.title,
            address = result.subtitle
        )
    }

    fun focusLocation(
        latitude: Double,
        longitude: Double,
        label: String? = null,
        address: String? = null,
        zoom: Double = 16.5
    ) {
        reverseGeocodeJob?.cancel()
        _mapState.update {
            it.copy(
                selectedLat = latitude,
                selectedLng = longitude,
                selectedLabel = label?.takeIf { s -> s.isNotBlank() }
                    ?: CoordinateParser.format(latitude, longitude),
                selectedAddress = address?.takeIf { s -> s.isNotBlank() }
                    ?: CoordinateParser.format(latitude, longitude),
                isResolvingAddress = false,
                cameraCommand = MapCameraCommand(latitude, longitude, zoom)
            )
        }
    }

    fun toggleMockCurrentSelection() {
        if (mockSession.value.isMocking) {
            stopMock()
        } else {
            val state = _mapState.value
            startMock(
                latitude = state.selectedLat,
                longitude = state.selectedLng,
                label = state.selectedLabel,
                address = state.selectedAddress
            )
        }
    }

    fun startMock(
        latitude: Double,
        longitude: Double,
        label: String,
        address: String?,
        savedLocationId: Long? = null
    ) {
        refreshEnvironmentStatus()
        if (!_envStatus.value.isReady) {
            _showSetupSheet.value = true
            return
        }

        focusLocation(latitude, longitude, label, address)
        MockLocationService.start(
            context = appContext,
            latitude = latitude,
            longitude = longitude,
            label = label,
            savedLocationId = savedLocationId
        )

        viewModelScope.launch {
            repository.saveLastPoint(latitude, longitude)
            repository.recordHistory(
                label = label,
                address = address,
                latitude = latitude,
                longitude = longitude,
                savedLocationId = savedLocationId
            )
            _messages.tryEmit("Lokasi palsu aktif di $label")
        }
    }

    fun stopMock() {
        MockLocationService.stop(appContext)
        _messages.tryEmit("Lokasi palsu dimatikan")
    }

    fun saveCurrentAsPin(customName: String) {
        val state = _mapState.value
        saveAsPin(
            name = customName,
            address = state.selectedAddress,
            latitude = state.selectedLat,
            longitude = state.selectedLng
        )
    }

    fun saveAsPin(name: String, address: String?, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            repository.saveLocation(
                name = name,
                address = address,
                latitude = latitude,
                longitude = longitude,
                isPinned = true
            )
            _messages.tryEmit("Lokasi berhasil disimpan")
        }
    }

    fun togglePin(item: SavedLocation) {
        viewModelScope.launch {
            repository.togglePin(item.id, !item.isPinned)
        }
    }

    fun renamePin(id: Long, newName: String) {
        viewModelScope.launch {
            repository.renameSavedLocation(id, newName)
            _messages.tryEmit("Nama lokasi berhasil diubah")
        }
    }

    fun deleteSaved(item: SavedLocation) {
        viewModelScope.launch {
            repository.deleteSavedLocation(item.id)
            _messages.tryEmit("\"${item.name}\" berhasil dihapus")
        }
    }

    fun onPinnedFilterChange(query: String) {
        _pinnedFilter.value = query
    }

    fun onHistoryFilterChange(query: String) {
        _historyFilter.value = query
    }

    fun deleteHistoryItem(item: MockHistoryItem) {
        viewModelScope.launch {
            repository.deleteHistoryItem(item.id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _messages.tryEmit("Seluruh riwayat berhasil dihapus")
        }
    }

    fun clearServiceError() {
        mockStateHolder.clearError()
    }

    private fun resolveAddressDebounced(latitude: Double, longitude: Double, delayMs: Long) {
        reverseGeocodeJob?.cancel()
        reverseGeocodeJob = viewModelScope.launch {
            delay(delayMs)
            _mapState.update { it.copy(isResolvingAddress = true) }
            val resolved = repository.reverseGeocode(latitude, longitude)
            _mapState.update { state ->
                if (resolved != null) {
                    state.copy(
                        selectedLabel = resolved.first,
                        selectedAddress = resolved.second,
                        isResolvingAddress = false
                    )
                } else {
                    state.copy(
                        selectedLabel = CoordinateParser.format(latitude, longitude),
                        selectedAddress = "Titik koordinat terpilih",
                        isResolvingAddress = false
                    )
                }
            }
        }
    }
}
