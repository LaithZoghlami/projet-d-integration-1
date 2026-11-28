package com.mototaxi.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mototaxi.app.data.model.DriverRegisterRequest
import com.mototaxi.app.data.model.RegisterRequest
import com.mototaxi.app.data.model.Role
import com.mototaxi.app.data.model.VehicleType
import com.mototaxi.app.data.repository.MotoTaxiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(private val repository: MotoTaxiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    fun login(email: String, password: String, onSuccess: (Role) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(error = "Veuillez remplir l'email et le mot de passe")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.login(email.trim(), password)
                .onSuccess { auth ->
                    _uiState.value = AuthUiState()
                    onSuccess(auth.role)
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState(error = err.message ?: "Échec de connexion")
                }
        }
    }

    fun registerCustomer(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: (Role) -> Unit
    ) {
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || phone.isBlank() || password.length < 6) {
            _uiState.value = AuthUiState(error = "Tous les champs sont requis (mot de passe min. 6 caractères)")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.registerCustomer(
                RegisterRequest(firstName.trim(), lastName.trim(), email.trim(), phone.trim(), password, Role.CUSTOMER)
            )
                .onSuccess { auth ->
                    _uiState.value = AuthUiState()
                    onSuccess(auth.role)
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState(error = err.message ?: "Échec d'inscription")
                }
        }
    }

    fun registerDriver(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        licenseNumber: String,
        vehiclePlate: String,
        vehicleType: VehicleType,
        onSuccess: () -> Unit
    ) {
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || phone.isBlank() ||
            password.length < 6 || vehiclePlate.isBlank() || licenseNumber.isBlank()
        ) {
            _uiState.value = AuthUiState(error = "Veuillez remplir toutes les informations chauffeur")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.registerDriver(
                DriverRegisterRequest(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    password = password,
                    licenseNumber = licenseNumber.trim(),
                    vehicleType = vehicleType,
                    vehiclePlate = vehiclePlate.trim()
                )
            )
                .onSuccess {
                    _uiState.value = AuthUiState(
                        successMessage = "Compte chauffeur créé ! En attente de validation par l'administrateur."
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState(error = err.message ?: "Échec d'inscription chauffeur")
                }
        }
    }
}
