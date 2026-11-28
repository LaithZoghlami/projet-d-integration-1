package com.mototaxi.app.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mototaxi.app.data.model.Driver
import com.mototaxi.app.data.model.DriverDashboardStats
import com.mototaxi.app.data.model.RideResponse
import com.mototaxi.app.data.repository.MotoTaxiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DriverUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val driver: Driver? = null,
    val stats: DriverDashboardStats? = null,
    val activeRide: RideResponse? = null,
    val pendingRides: List<RideResponse> = emptyList(),
    val history: List<RideResponse> = emptyList(),
    val totalEarnings: Double = 0.0
)

class DriverViewModel(private val repository: MotoTaxiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverUiState())
    val uiState: StateFlow<DriverUiState> = _uiState.asStateFlow()

    fun loadDriverData(userId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getDriverByUserId(userId)
                .onSuccess { driver ->
                    _uiState.value = _uiState.value.copy(driver = driver)
                    refreshForDriver(driver.id)
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun refreshForDriver(driverId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val stats = repository.getDriverDashboardStats(driverId).getOrNull()
            val active = repository.getActiveRideForDriver(driverId).getOrNull()
            val pending = repository.getPendingRides(driverId).getOrDefault(emptyList())
            val history = repository.getDriverRides(driverId).getOrDefault(emptyList())
            val earnings = repository.getDriverEarnings(driverId).getOrDefault(stats?.totalEarnings ?: 0.0)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                stats = stats,
                activeRide = active,
                pendingRides = pending,
                history = history,
                totalEarnings = earnings
            )
        }
    }

    fun toggleAvailability() {
        val d = _uiState.value.driver ?: return
        viewModelScope.launch {
            repository.setDriverAvailability(d.id, !d.available)
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        driver = updated,
                        message = if (updated.available) "Vous êtes maintenant En service" else "Vous êtes Hors service"
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(error = err.message)
                }
        }
    }

    fun acceptRide(rideId: Long) {
        val d = _uiState.value.driver ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.acceptRide(rideId, d.id)
                .onSuccess { ride ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        activeRide = ride,
                        message = "Course #$rideId acceptée !"
                    )
                    refreshForDriver(d.id)
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun startRide(rideId: Long) {
        val d = _uiState.value.driver ?: return
        viewModelScope.launch {
            repository.startRide(rideId)
                .onSuccess { ride ->
                    _uiState.value = _uiState.value.copy(activeRide = ride, message = "Course démarrée")
                    refreshForDriver(d.id)
                }
                .onFailure { err -> _uiState.value = _uiState.value.copy(error = err.message) }
        }
    }

    fun completeRide(rideId: Long) {
        val d = _uiState.value.driver ?: return
        viewModelScope.launch {
            repository.completeRide(rideId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(activeRide = null, message = "Course terminée !")
                    refreshForDriver(d.id)
                }
                .onFailure { err -> _uiState.value = _uiState.value.copy(error = err.message) }
        }
    }
}
