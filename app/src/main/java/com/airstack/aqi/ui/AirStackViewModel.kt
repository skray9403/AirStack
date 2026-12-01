package com.airstack.aqi.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.airstack.aqi.data.AirQualityUiState
import com.airstack.aqi.data.AirSyncWorker
import com.airstack.aqi.data.AppViewMode
import com.airstack.aqi.data.LocationZone
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.data.NonGovAirRepository
import com.airstack.aqi.data.StackModule
import com.airstack.aqi.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AirStackViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NonGovAirRepository(application)

    private val _uiState = MutableStateFlow(
        AirQualityUiState(
            snapshots = repo.loadCachedSnapshots(),
            tasks = repo.loadTasks(),
            selectedDate = repo.loadSelectedDate(),
            enabledModules = repo.loadEnabledModules()
        )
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

    fun selectDate(date: String) {
        repo.saveSelectedDate(date)
        _uiState.update { it.copy(selectedDate = date) }
        viewModelScope.launch { AirSyncWorker.updateAllAirStackWidgets(getApplication()) }
    }

    fun toggleTask(taskId: String) {
        val updated = repo.toggleTaskCompleted(taskId)
        _uiState.update { it.copy(tasks = updated) }
        viewModelScope.launch { AirSyncWorker.updateAllAirStackWidgets(getApplication()) }
    }

    fun toggleModule(module: StackModule) {
        val current = _uiState.value.enabledModules.toMutableList()
        if (module in current) {
            if (current.size > 1) current.remove(module)
        } else {
            current.add(module)
        }
        repo.saveEnabledModules(current)
        _uiState.update { it.copy(enabledModules = current) }
        viewModelScope.launch { AirSyncWorker.updateAllAirStackWidgets(getApplication()) }
    }

    fun moveModuleUp(module: StackModule) {
        val current = _uiState.value.enabledModules.toMutableList()
        val idx = current.indexOf(module)
        if (idx > 0) {
            current.removeAt(idx)
            current.add(idx - 1, module)
            repo.saveEnabledModules(current)
            _uiState.update { it.copy(enabledModules = current) }
            viewModelScope.launch { AirSyncWorker.updateAllAirStackWidgets(getApplication()) }
        }
    }

    fun cycleTheme() {
        _uiState.update { state ->
            val modes = ThemeMode.entries
            state.copy(themeMode = modes[(modes.indexOf(state.themeMode) + 1) % modes.size])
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
                    AirSyncWorker.updateAllAirStackWidgets(getApplication())
                }
                .onFailure {
                    _uiState.update {
                        it.copy(isRefreshing = false, statusMessage = "Offline — showing cached non-gov snapshot.")
                    }
                }
        }
    }
}
