package com.mototaxi.app.data.model

import com.google.gson.annotations.SerializedName

enum class Role {
    CUSTOMER, DRIVER, ADMIN
}

enum class VehicleType {
    MOTO, TAXI, EXPRESS
}

enum class RideStatus {
    PENDING, ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED
}

enum class DriverStatus {
    PENDING, VALIDATED, REFUSED
}

data class AuthRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: Role = Role.CUSTOMER
)

data class DriverRegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: Role = Role.DRIVER,
    val licenseNumber: String,
    val vehicleType: VehicleType = VehicleType.MOTO,
    val vehiclePlate: String
)

data class AuthResponse(
    val token: String,
    val role: Role,
    val userId: Long,
    val fullName: String,
    val email: String? = null,
    val phone: String? = null
)

data class User(
    val id: Long,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: Role = Role.CUSTOMER,
    val avatarUrl: String? = null,
    val createdAt: String? = null
)

data class DriverUserSummary(
    val id: Long,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = ""
)

data class Driver(
    val id: Long,
    val user: DriverUserSummary? = null,
    val licenseNumber: String = "",
    val vehicleType: VehicleType = VehicleType.MOTO,
    val vehiclePlate: String = "",
    @SerializedName("available", alternate = ["isAvailable"])
    val available: Boolean = false,
    val status: DriverStatus = DriverStatus.PENDING,
    val currentLat: Double? = null,
    val currentLng: Double? = null,
    val totalEarnings: Double = 0.0
)

data class PriceEstimateRequest(
    val originLat: Double,
    val originLng: Double,
    val destLat: Double,
    val destLng: Double,
    val vehicleType: VehicleType
)

data class PriceEstimateResponse(
    val estimatedPrice: Double,
    val distance: Double,
    val durationMinutes: Int
)

data class RideRequest(
    val originAddress: String,
    val originLat: Double,
    val originLng: Double,
    val destAddress: String,
    val destLat: Double,
    val destLng: Double,
    val vehicleType: VehicleType,
    val customerId: Long? = null
)

data class RideResponse(
    val id: Long,
    val driverName: String? = null,
    val driverPhone: String? = null,
    val driverPlate: String? = null,
    val driverRating: Double? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val originAddress: String = "",
    val originLat: Double? = null,
    val originLng: Double? = null,
    val destAddress: String = "",
    val destLat: Double? = null,
    val destLng: Double? = null,
    val estimatedPrice: Double = 0.0,
    val finalPrice: Double? = null,
    val vehicleType: VehicleType? = VehicleType.MOTO,
    val status: RideStatus = RideStatus.PENDING,
    val requestedAt: String = "",
    val completedAt: String? = null
)

data class Tariff(
    val id: Long? = null,
    val vehicleType: VehicleType,
    val basePrice: Double,
    val pricePerKm: Double
)

data class TariffRequest(
    val basePrice: Double,
    val pricePerKm: Double
)

data class ChatMessage(
    val id: Long? = null,
    val rideId: Long,
    val senderId: Long,
    val senderName: String,
    val senderRole: String,
    val content: String,
    val timestamp: String? = null
)

data class SendChatRequest(
    val content: String,
    val senderName: String,
    val senderRole: String,
    val senderId: Long
)

data class RatingRequest(
    val rideId: Long,
    val stars: Int,
    val comment: String? = null
)

data class RatingResponse(
    val id: Long? = null,
    val stars: Int = 5,
    val comment: String? = null
)

data class PaymentRequest(
    val rideId: Long,
    val method: String = "CASH"
)

data class PaymentResponse(
    val id: Long,
    val amount: Double? = null,
    val method: String? = null,
    val status: String? = null
)

data class PagedResponse<T>(
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 10,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)

data class AdminStats(
    val activeRides: Long = 0,
    val onlineDrivers: Long = 0,
    val revenueToday: Double = 0.0,
    val pendingDrivers: Long = 0,
    val totalDrivers: Long = 0,
    val totalRides: Long = 0
)

data class DriverDashboardStats(
    val todayEarnings: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val todayRidesCount: Long = 0,
    val averageRating: Double = 5.0,
    val recentRides: List<RideResponse> = emptyList()
)

data class ResetPasswordRequest(
    val newPassword: String
)

data class QuickDestination(
    val name: String,
    val subtext: String,
    val priceHint: String,
    val lat: Double,
    val lng: Double
)
