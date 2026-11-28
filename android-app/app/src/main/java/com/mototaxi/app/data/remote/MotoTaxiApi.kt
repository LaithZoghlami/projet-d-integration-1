package com.mototaxi.app.data.remote

import com.mototaxi.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface MotoTaxiApi {

    // --- Auth ---
    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/register/driver")
    suspend fun registerDriver(@Body request: DriverRegisterRequest): Response<AuthResponse>

    // --- Users ---
    @GET("users/me")
    suspend fun getCurrentUser(): Response<User>

    @PUT("users/me")
    suspend fun updateMyProfile(@Body user: User): Response<User>

    // --- Rides ---
    @POST("rides/estimate")
    suspend fun estimatePrice(@Body request: PriceEstimateRequest): Response<PriceEstimateResponse>

    @POST("rides")
    suspend fun requestRide(@Body request: RideRequest): Response<RideResponse>

    @GET("rides/{id}")
    suspend fun getRideById(@Path("id") id: Long): Response<RideResponse>

    @PUT("rides/{id}/accept")
    suspend fun acceptRide(
        @Path("id") id: Long,
        @Query("driverId") driverId: Long? = null
    ): Response<RideResponse>

    @PUT("rides/{id}/start")
    suspend fun startRide(@Path("id") id: Long): Response<RideResponse>

    @PUT("rides/{id}/complete")
    suspend fun completeRide(@Path("id") id: Long): Response<RideResponse>

    @PUT("rides/{id}/cancel")
    suspend fun cancelRide(@Path("id") id: Long): Response<RideResponse>

    @GET("rides/customer/{id}")
    suspend fun getCustomerRides(@Path("id") customerId: Long): Response<List<RideResponse>>

    @GET("rides/driver/{id}")
    suspend fun getDriverRides(@Path("id") driverId: Long): Response<List<RideResponse>>

    @GET("rides/pending")
    suspend fun getPendingRides(@Query("driverId") driverId: Long? = null): Response<List<RideResponse>>

    @GET("rides/driver/{id}/active")
    suspend fun getActiveRideForDriver(@Path("id") driverId: Long): Response<RideResponse?>

    // --- Chat ---
    @GET("rides/{id}/messages")
    suspend fun getChatMessages(@Path("id") rideId: Long): Response<List<ChatMessage>>

    @POST("rides/{id}/messages")
    suspend fun sendChatMessage(
        @Path("id") rideId: Long,
        @Body request: SendChatRequest
    ): Response<ChatMessage>

    // --- Drivers ---
    @GET("drivers/me")
    suspend fun getCurrentDriver(): Response<Driver>

    @GET("drivers/user/{userId}")
    suspend fun getDriverByUserId(@Path("userId") userId: Long): Response<Driver>

    @PUT("drivers/{id}/availability")
    suspend fun setDriverAvailability(
        @Path("id") id: Long,
        @Body payload: Map<String, Boolean>
    ): Response<Driver>

    @GET("drivers/{id}/earnings")
    suspend fun getDriverEarnings(@Path("id") id: Long): Response<Map<String, Double>>

    @GET("drivers/{id}/dashboard-stats")
    suspend fun getDriverDashboardStats(@Path("id") id: Long): Response<DriverDashboardStats>

    @PUT("drivers/{id}/location")
    suspend fun updateDriverLocation(
        @Path("id") id: Long,
        @Body payload: Map<String, Double>
    ): Response<Driver>

    // --- Tariffs ---
    @GET("tariffs")
    suspend fun getAllTariffs(): Response<List<Tariff>>

    // --- Ratings ---
    @POST("ratings")
    suspend fun rateDriver(@Body request: RatingRequest): Response<RatingResponse>

    // --- Payments ---
    @POST("payments")
    suspend fun createPayment(@Body request: PaymentRequest): Response<PaymentResponse>

    @PUT("payments/{id}/confirm")
    suspend fun confirmPayment(@Path("id") id: Long): Response<PaymentResponse>

    @GET("payments/ride/{rideId}")
    suspend fun getPaymentByRide(@Path("rideId") rideId: Long): Response<PaymentResponse>

    // --- Admin ---
    @GET("admin/stats")
    suspend fun getAdminStats(): Response<AdminStats>

    @GET("admin/drivers")
    suspend fun getAllDrivers(): Response<List<Driver>>

    @GET("admin/drivers/pending")
    suspend fun getPendingDrivers(): Response<List<Driver>>

    @PUT("admin/drivers/{id}/validate")
    suspend fun validateDriver(@Path("id") id: Long): Response<Driver>

    @PUT("admin/drivers/{id}/refuse")
    suspend fun refuseDriver(@Path("id") id: Long): Response<Driver>

    @DELETE("admin/drivers/{id}")
    suspend fun deleteDriver(@Path("id") id: Long): Response<Map<String, String>>

    @GET("admin/rides")
    suspend fun getAllRides(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 30
    ): Response<PagedResponse<RideResponse>>

    @GET("admin/users")
    suspend fun getAllUsers(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 30
    ): Response<PagedResponse<User>>

    @DELETE("admin/users/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<Map<String, String>>

    @POST("admin/users/{id}/reset-password")
    suspend fun resetUserPassword(
        @Path("id") id: Long,
        @Body request: ResetPasswordRequest
    ): Response<Map<String, String>>

    @PUT("admin/tariffs/{vehicleType}")
    suspend fun updateTariff(
        @Path("vehicleType") vehicleType: VehicleType,
        @Body request: TariffRequest
    ): Response<Tariff>
}
