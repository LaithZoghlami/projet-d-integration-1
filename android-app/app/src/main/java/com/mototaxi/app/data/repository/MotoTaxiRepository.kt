package com.mototaxi.app.data.repository

import com.mototaxi.app.data.local.SessionDataStore
import com.mototaxi.app.data.model.*
import com.mototaxi.app.data.remote.MotoTaxiApi
import com.mototaxi.app.data.remote.RetrofitClient
import org.json.JSONObject
import retrofit2.Response

class MotoTaxiRepository(
    private val sessionDataStore: SessionDataStore,
    private val onUnauthorized: () -> Unit = {}
) {
    private suspend fun api(): MotoTaxiApi {
        val url = sessionDataStore.getBaseUrlOnce()
        return RetrofitClient.getApi(sessionDataStore, url, onUnauthorized)
    }

    private suspend fun <T> safeCall(call: suspend (MotoTaxiApi) -> Response<T>): Result<T> {
        return try {
            val response = call(api())
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Réponse vide du serveur"))
                }
            } else {
                val errBody = response.errorBody()?.string().orEmpty()
                val msg = parseErrorMessage(errBody, response.code())
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Erreur réseau"))
        }
    }

    private fun parseErrorMessage(raw: String, code: Int): String {
        if (raw.isNotBlank()) {
            try {
                val json = JSONObject(raw)
                if (json.has("message")) return json.getString("message")
                if (json.has("error")) return json.getString("error")
            } catch (_: Exception) {
            }
        }
        return when (code) {
            401 -> "Session expirée ou identifiants invalides"
            403 -> "Accès refusé pour ce rôle"
            404 -> "Ressource introuvable"
            else -> "Erreur serveur ($code)"
        }
    }

    // --- Auth ---
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        val res = safeCall { it.login(AuthRequest(email, password)) }
        res.onSuccess { auth -> sessionDataStore.saveSession(auth, email) }
        return res
    }

    suspend fun registerCustomer(req: RegisterRequest): Result<AuthResponse> {
        val res = safeCall { it.register(req) }
        res.onSuccess { auth -> sessionDataStore.saveSession(auth, req.email) }
        return res
    }

    suspend fun registerDriver(req: DriverRegisterRequest): Result<AuthResponse> {
        return safeCall { it.registerDriver(req) }
    }

    suspend fun logout() {
        sessionDataStore.clearSession()
    }

    // --- User ---
    suspend fun getCurrentUser(): Result<User> = safeCall { it.getCurrentUser() }
    suspend fun updateProfile(user: User): Result<User> = safeCall { it.updateMyProfile(user) }

    // --- Rides ---
    suspend fun estimatePrice(
        originLat: Double, originLng: Double,
        destLat: Double, destLng: Double,
        vehicleType: VehicleType
    ): Result<PriceEstimateResponse> = safeCall {
        it.estimatePrice(PriceEstimateRequest(originLat, originLng, destLat, destLng, vehicleType))
    }

    suspend fun requestRide(req: RideRequest): Result<RideResponse> = safeCall { it.requestRide(req) }
    suspend fun getRideById(id: Long): Result<RideResponse> = safeCall { it.getRideById(id) }
    suspend fun acceptRide(id: Long, driverId: Long): Result<RideResponse> = safeCall { it.acceptRide(id, driverId) }
    suspend fun startRide(id: Long): Result<RideResponse> = safeCall { it.startRide(id) }
    suspend fun completeRide(id: Long): Result<RideResponse> = safeCall { it.completeRide(id) }
    suspend fun cancelRide(id: Long): Result<RideResponse> = safeCall { it.cancelRide(id) }
    suspend fun getCustomerRides(customerId: Long): Result<List<RideResponse>> = safeCall { it.getCustomerRides(customerId) }
    suspend fun getDriverRides(driverId: Long): Result<List<RideResponse>> = safeCall { it.getDriverRides(driverId) }
    suspend fun getPendingRides(driverId: Long? = null): Result<List<RideResponse>> = safeCall { it.getPendingRides(driverId) }

    suspend fun getActiveRideForDriver(driverId: Long): Result<RideResponse?> {
        return try {
            val response = api().getActiveRideForDriver(driverId)
            if (response.isSuccessful) Result.success(response.body())
            else Result.success(null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Chat ---
    suspend fun getChatMessages(rideId: Long): Result<List<ChatMessage>> = safeCall { it.getChatMessages(rideId) }
    suspend fun sendChatMessage(
        rideId: Long, content: String, senderName: String, senderRole: String, senderId: Long
    ): Result<ChatMessage> = safeCall {
        it.sendChatMessage(rideId, SendChatRequest(content, senderName, senderRole, senderId))
    }

    // --- Driver ---
    suspend fun getDriverByUserId(userId: Long): Result<Driver> = safeCall { it.getDriverByUserId(userId) }
    suspend fun setDriverAvailability(driverId: Long, available: Boolean): Result<Driver> =
        safeCall { it.setDriverAvailability(driverId, mapOf("available" to available)) }
    suspend fun getDriverDashboardStats(driverId: Long): Result<DriverDashboardStats> =
        safeCall { it.getDriverDashboardStats(driverId) }
    suspend fun getDriverEarnings(driverId: Long): Result<Double> =
        safeCall { it.getDriverEarnings(driverId) }.map { it["totalEarnings"] ?: 0.0 }

    // --- Tariffs, Ratings, Payments ---
    suspend fun getAllTariffs(): Result<List<Tariff>> = safeCall { it.getAllTariffs() }
    suspend fun rateDriver(rideId: Long, stars: Int, comment: String?): Result<RatingResponse> =
        safeCall { it.rateDriver(RatingRequest(rideId, stars, comment)) }
    suspend fun createPayment(rideId: Long, method: String = "CASH"): Result<PaymentResponse> =
        safeCall { it.createPayment(PaymentRequest(rideId, method)) }

    // --- Admin ---
    suspend fun getAdminStats(): Result<AdminStats> = safeCall { it.getAdminStats() }
    suspend fun getAllDrivers(): Result<List<Driver>> = safeCall { it.getAllDrivers() }
    suspend fun validateDriver(id: Long): Result<Driver> = safeCall { it.validateDriver(id) }
    suspend fun refuseDriver(id: Long): Result<Driver> = safeCall { it.refuseDriver(id) }
    suspend fun getAllRides(): Result<List<RideResponse>> = safeCall { it.getAllRides(0, 50) }.map { it.content }
    suspend fun getAllUsers(): Result<List<User>> = safeCall { it.getAllUsers(0, 50) }.map { it.content }
    suspend fun deleteUser(id: Long): Result<Unit> = safeCall { it.deleteUser(id) }.map { }
    suspend fun resetUserPassword(id: Long, newPassword: String): Result<String> =
        safeCall { it.resetUserPassword(id, ResetPasswordRequest(newPassword)) }.map { it["message"] ?: "OK" }
    suspend fun updateTariff(vehicleType: VehicleType, basePrice: Double, pricePerKm: Double): Result<Tariff> =
        safeCall { it.updateTariff(vehicleType, TariffRequest(basePrice, pricePerKm)) }
}
