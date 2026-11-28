package com.mototaxi.app.ui.screens.client

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mototaxi.app.data.model.*
import com.mototaxi.app.data.repository.MotoTaxiRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClientUiState(
    val isLoading: Boolean = false,
    val isEstimating: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val originAddress: String = "El Menzah 6, Tunis",
    val originLat: Double = 36.8345,
    val originLng: Double = 10.1800,
    val destAddress: String = "Avenue Habib Bourguiba, Centre Ville",
    val destLat: Double = 36.8008,
    val destLng: Double = 10.1865,
    val selectedVehicle: VehicleType = VehicleType.MOTO,
    val estimate: PriceEstimateResponse? = null,
    val activeRide: RideResponse? = null,
    val history: List<RideResponse> = emptyList(),
    val userProfile: User? = null,
    val ratingSubmitted: Boolean = false
)

class ClientViewModel(private val repository: MotoTaxiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ClientUiState())
    val uiState: StateFlow<ClientUiState> = _uiState.asStateFlow()

    val popularDestinations = listOf(
        QuickDestination("Avenue Habib Bourguiba", "Centre Ville, Tunis", "5 - 8 TND", 36.8008, 10.1865),
        QuickDestination("Les Berges du Lac 1", "Affaires & Cafés", "6 - 9 TND", 36.8320, 10.2310),
        QuickDestination("Les Berges du Lac 2", "Ambassades & Boutiques", "7 - 10 TND", 36.8455, 10.2708),
        QuickDestination("La Marsa Plage", "Banlieue Nord, Tunis", "9 - 14 TND", 36.8782, 10.3247),
        QuickDestination("Ennasr 2", "Avenue Hédi Nouira", "4 - 7 TND", 36.8422, 10.1132),
        QuickDestination("Centre Urbain Nord", "Pôle Technologique & INSAT", "4 - 7 TND", 36.8480, 10.1980),
        QuickDestination("Carthage Byrsa", "Site Historique & Banlieue", "8 - 12 TND", 36.8525, 10.3233),
        QuickDestination("Aéroport Tunis-Carthage", "Terminal 1 & 2", "6 - 9 TND", 36.8510, 10.2272)
    )

    init {
        estimateCurrentRoute()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, message = null)
    }

    fun selectDestination(dest: QuickDestination) {
        _uiState.value = _uiState.value.copy(
            destAddress = "${dest.name}, ${dest.subtext}",
            destLat = dest.lat,
            destLng = dest.lng
        )
        estimateCurrentRoute()
    }

    fun selectMapDestination(lat: Double, lng: Double) {
        _uiState.value = _uiState.value.copy(
            destAddress = String.format(java.util.Locale.US, "Point sur carte (%.4f, %.4f)", lat, lng),
            destLat = lat,
            destLng = lng
        )
        estimateCurrentRoute()
    }

    fun updateOriginAddress(address: String) {
        _uiState.value = _uiState.value.copy(originAddress = address)
    }

    fun updateDestAddress(address: String) {
        _uiState.value = _uiState.value.copy(destAddress = address)
    }

    fun selectVehicle(type: VehicleType) {
        _uiState.value = _uiState.value.copy(selectedVehicle = type)
        estimateCurrentRoute()
    }

    fun estimateCurrentRoute() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isEstimating = true, error = null)
            repository.estimatePrice(s.originLat, s.originLng, s.destLat, s.destLng, s.selectedVehicle)
                .onSuccess { est ->
                    _uiState.value = _uiState.value.copy(isEstimating = false, estimate = est)
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isEstimating = false,
                        estimate = PriceEstimateResponse(estimatedPrice = 5.5, distance = 4.2, durationMinutes = 10)
                    )
                }
        }
    }

    fun orderRide(customerId: Long, onCreated: (Long) -> Unit) {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val req = RideRequest(
                originAddress = s.originAddress,
                originLat = s.originLat,
                originLng = s.originLng,
                destAddress = s.destAddress,
                destLat = s.destLat,
                destLng = s.destLng,
                vehicleType = s.selectedVehicle,
                customerId = customerId
            )
            repository.requestRide(req)
                .onSuccess { ride ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        activeRide = ride,
                        ratingSubmitted = false
                    )
                    onCreated(ride.id)
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun loadRide(rideId: Long) {
        viewModelScope.launch {
            repository.getRideById(rideId)
                .onSuccess { ride -> _uiState.value = _uiState.value.copy(activeRide = ride) }
                .onFailure { err -> _uiState.value = _uiState.value.copy(error = err.message) }
        }
    }

    suspend fun pollRide(rideId: Long) {
        while (true) {
            repository.getRideById(rideId).onSuccess { ride ->
                _uiState.value = _uiState.value.copy(activeRide = ride)
                if (ride.status == RideStatus.COMPLETED || ride.status == RideStatus.CANCELLED) {
                    return
                }
            }
            delay(4000)
        }
    }

    fun cancelRide(rideId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.cancelRide(rideId)
                .onSuccess { ride ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        activeRide = ride,
                        message = "Course annulée"
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun submitRatingAndPayment(rideId: Long, stars: Int, comment: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.createPayment(rideId, "CASH")
            repository.rateDriver(rideId, stars, comment.ifBlank { null })
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        ratingSubmitted = true,
                        message = "Merci pour votre note ($stars ★) !"
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun loadHistory(customerId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getCustomerRides(customerId)
                .onSuccess { list ->
                    _uiState.value = _uiState.value.copy(isLoading = false, history = list)
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getCurrentUser()
                .onSuccess { user -> _uiState.value = _uiState.value.copy(isLoading = false, userProfile = user) }
                .onFailure { err -> _uiState.value = _uiState.value.copy(isLoading = false, error = err.message) }
        }
    }

    fun updateProfile(firstName: String, lastName: String, phone: String) {
        val current = _uiState.value.userProfile ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val updated = current.copy(firstName = firstName.trim(), lastName = lastName.trim(), phone = phone.trim())
            repository.updateProfile(updated)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        userProfile = user,
                        message = "Profil mis à jour"
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }
}
