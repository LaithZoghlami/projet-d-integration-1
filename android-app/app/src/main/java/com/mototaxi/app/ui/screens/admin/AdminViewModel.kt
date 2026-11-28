package com.mototaxi.app.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mototaxi.app.data.model.*
import com.mototaxi.app.data.repository.MotoTaxiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val stats: AdminStats = AdminStats(),
    val drivers: List<Driver> = emptyList(),
    val rides: List<RideResponse> = emptyList(),
    val tariffs: List<Tariff> = emptyList(),
    val users: List<User> = emptyList()
)

class AdminViewModel(private val repository: MotoTaxiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val stats = repository.getAdminStats().getOrDefault(AdminStats())
            val drivers = repository.getAllDrivers().getOrDefault(emptyList())
            val rides = repository.getAllRides().getOrDefault(emptyList())
            val tariffs = repository.getAllTariffs().getOrDefault(emptyList())
            val users = repository.getAllUsers().getOrDefault(emptyList())
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                stats = stats,
                drivers = drivers,
                rides = rides,
                tariffs = tariffs,
                users = users
            )
        }
    }

    fun validateDriver(driverId: Long) {
        viewModelScope.launch {
            repository.validateDriver(driverId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(message = "Chauffeur #$driverId validé")
                    loadAll()
                }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    fun refuseDriver(driverId: Long) {
        viewModelScope.launch {
            repository.refuseDriver(driverId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(message = "Chauffeur #$driverId refusé")
                    loadAll()
                }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    fun updateTariff(vehicleType: VehicleType, basePrice: Double, pricePerKm: Double) {
        viewModelScope.launch {
            repository.updateTariff(vehicleType, basePrice, pricePerKm)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(message = "Tarif $vehicleType mis à jour")
                    loadAll()
                }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    fun resetPassword(userId: Long, newPassword: String) {
        viewModelScope.launch {
            repository.resetUserPassword(userId, newPassword)
                .onSuccess { msg -> _uiState.value = _uiState.value.copy(message = msg) }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    fun deleteUser(userId: Long) {
        viewModelScope.launch {
            repository.deleteUser(userId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(message = "Compte supprimé")
                    loadAll()
                }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}
