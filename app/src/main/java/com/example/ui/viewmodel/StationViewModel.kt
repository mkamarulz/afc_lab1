package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.FareMediaType
import com.example.data.model.GateSimulationResult
import com.example.data.model.Station
import com.example.data.model.StationDataset
import com.example.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StationDataState {
  data object Loading : StationDataState
  data class Success(val dataset: StationDataset) : StationDataState
  data class Error(val message: String) : StationDataState
}

data class StationUiState(
  val dataState: StationDataState = StationDataState.Loading,
  val searchQuery: String = "",
  val selectedStationCode: String? = null,
  val selectedMediaType: FareMediaType = FareMediaType.STORED_VALUE_CARD,
  val lastSimulation: GateSimulationResult? = null,
) {
  val allStations: List<Station>
    get() = (dataState as? StationDataState.Success)?.dataset?.stations.orEmpty()

  val filteredStations: List<Station>
    get() {
      val trimmed = searchQuery.trim()
      if (trimmed.isEmpty()) return allStations
      return allStations.filter { station ->
        station.name.contains(trimmed, ignoreCase = true)
      }
    }

  val selectedStation: Station?
    get() = allStations.firstOrNull { it.code == selectedStationCode }

  val datasetDisclaimer: String?
    get() = (dataState as? StationDataState.Success)?.dataset?.disclaimer

  val totalStations: Int
    get() = allStations.size
}

class StationViewModel(
  private val repository: StationRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(StationUiState())
  val uiState: StateFlow<StationUiState> = _uiState.asStateFlow()

  init {
    loadStations()
  }

  fun loadStations() {
    viewModelScope.launch {
      _uiState.update { it.copy(dataState = StationDataState.Loading) }
      runCatching { repository.loadStationDataset() }
        .onSuccess { dataset ->
          _uiState.update {
            it.copy(dataState = StationDataState.Success(dataset))
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              dataState = StationDataState.Error(
                error.message ?: "Unable to read assets/stations.json"
              )
            )
          }
        }
    }
  }

  fun onSearchQueryChanged(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun clearSearch() {
    _uiState.update { it.copy(searchQuery = "") }
  }

  fun selectStation(stationCode: String?) {
    _uiState.update {
      it.copy(
        selectedStationCode = stationCode,
        lastSimulation = null,
      )
    }
  }

  fun navigateAdjacentStation(offset: Int) {
    val state = _uiState.value
    val stations = state.allStations
    val currentIndex = stations.indexOfFirst { it.code == state.selectedStationCode }
    if (currentIndex == -1) return
    val nextIndex = currentIndex + offset
    if (nextIndex in stations.indices) {
      selectStation(stations[nextIndex].code)
    }
  }

  fun selectMediaType(mediaType: FareMediaType) {
    _uiState.update { it.copy(selectedMediaType = mediaType, lastSimulation = null) }
  }

  fun simulateGatePass(isTapIn: Boolean) {
    val state = _uiState.value
    val station = state.selectedStation ?: return
    val media = state.selectedMediaType
    val txLabel = if (isTapIn) "SIM_ENTRY_OK" else "SIM_EXIT_OK"
    val steps = if (isTapIn) {
      listOf(
        "1. ${media.displayName} (${media.mediaCode}) detected by gate antenna.",
        "2. Gate SAM verifies key signature, expiry, and anti-passback flag.",
        "3. Gate writes entry stamp ${station.code} onto fare media.",
        "4. Barrier opens; event queued to Station Computer over local LAN.",
      )
    } else {
      listOf(
        "1. Exit gate reads entry stamp and validates against local hotlist.",
        "2. Distance fare looked up from Station Computer-synced tariff table.",
        "3. ${media.tapOutBehavior}",
        "4. Signed exit record batched to Station Computer → Central System.",
      )
    }
    val packet = """{ "sim": true, "event": "$txLabel", "station": "${station.code}", "media": "${media.mediaCode}", "sync": "AG→SC→CS" }"""
    val outcome = if (isTapIn) {
      "Barrier unlocked (simulated). Journey opened at ${station.name}."
    } else {
      "Barrier unlocked (simulated). Clearing batch queued for Central System."
    }

    _uiState.update {
      it.copy(
        lastSimulation = GateSimulationResult(
          stationCode = station.code,
          stationName = station.name,
          isTapIn = isTapIn,
          mediaType = media,
          steps = steps,
          samplePacket = packet,
          outcome = outcome,
        )
      )
    }
  }

  class Factory(private val repository: StationRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(StationViewModel::class.java)) {
        return StationViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
