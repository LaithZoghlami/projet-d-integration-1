package com.mototaxi.app.data.remote

import com.mototaxi.app.data.local.SessionDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AuthInterceptor(
    private val sessionDataStore: SessionDataStore,
    private val onUnauthorized: () -> Unit
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isAuthRoute = path.contains("/auth/login") || path.contains("/auth/register")

        val token = if (isAuthRoute) "" else runBlocking { sessionDataStore.getTokenOnce() }
        val request = if (token.isNotBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        val response = chain.proceed(request)
        if (response.code == 401 && !isAuthRoute) {
            runBlocking { sessionDataStore.clearSession() }
            onUnauthorized()
        }
        return response
    }
}

object RetrofitClient {
    @Volatile
    private var currentBaseUrl: String = SessionDataStore.DEFAULT_BASE_URL

    @Volatile
    private var apiInstance: MotoTaxiApi? = null

    fun getApi(
        sessionDataStore: SessionDataStore,
        baseUrl: String = SessionDataStore.DEFAULT_BASE_URL,
        onUnauthorized: () -> Unit = {}
    ): MotoTaxiApi {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        if (apiInstance == null || currentBaseUrl != normalized) {
            synchronized(this) {
                if (apiInstance == null || currentBaseUrl != normalized) {
                    currentBaseUrl = normalized
                    val logging = HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    }
                    val client = OkHttpClient.Builder()
                        .addInterceptor(AuthInterceptor(sessionDataStore, onUnauthorized))
                        .addInterceptor(logging)
                        .connectTimeout(15, TimeUnit.SECONDS)
                        .readTimeout(20, TimeUnit.SECONDS)
                        .writeTimeout(20, TimeUnit.SECONDS)
                        .build()

                    apiInstance = Retrofit.Builder()
                        .baseUrl(normalized)
                        .client(client)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(MotoTaxiApi::class.java)
                }
            }
        }
        return apiInstance!!
    }
}
