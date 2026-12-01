package com.airstack.aqi.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.airstack.aqi.data.AirQualityUiState
import com.airstack.aqi.data.AppViewMode
import com.airstack.aqi.data.LocationZone
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.data.NonGovAirRepository
import com.airstack.aqi.data.ThemeMode
import com.airstack.aqi.widget.AirQualityGlanceWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AirStackViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NonGovAirRepository(application)

    private val _uiState = MutableStateFlow(
        AirQualityUiState(snapshots = repo.loadCachedSnapshots())
    )
    val uiState: StateFlow<AirQualityUiState> = _uiState.asStateFlow()

    fun selectZone(zone: LocationZone) {
        _uiState.update { it.copy(activeZone = zone) }
    }

    fun selectMetric(metric: MetricFocus) {
        _uiState.update { it.copy(activeMetric = metric) }
    }

    fun selectViewMode(mode: AppViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun cycleTheme() {
        _uiState.update { state ->
            val modes = ThemeMode.entries
            val next = modes[(modes.indexOf(state.themeMode) + 1) % modes.size]
            state.copy(themeMode = next)
        }
    }

    fun refreshLive() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, statusMessage = null) }
            repo.refreshAll()
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            snapshots = updated,
                            isRefreshing = false,
                            statusMessage = "Synced live AirGradient optical + Copernicus CAMS feeds."
                        )
                    }
                    AirQualityGlanceWidget().updateAll(getApplication())
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            statusMessage = "Offline — showing cached non-gov snapshot."
                        )
                    }
                }
        }
    }
}
