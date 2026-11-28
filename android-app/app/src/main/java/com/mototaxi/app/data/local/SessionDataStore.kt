package com.mototaxi.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mototaxi.app.data.model.AuthResponse
import com.mototaxi.app.data.model.Role
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mototaxi_prefs")

data class UserSession(
    val token: String = "",
    val userId: Long = 0L,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: Role? = null
) {
    val isLoggedIn: Boolean get() = token.isNotBlank() && role != null
}

class SessionDataStore(private val context: Context) {

    companion object {
        const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/api/"

        private val KEY_TOKEN = stringPreferencesKey("encrypted_jwt_token")
        private val KEY_USER_ID = longPreferencesKey("user_id")
        private val KEY_FULL_NAME = stringPreferencesKey("full_name")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_PHONE = stringPreferencesKey("phone")
        private val KEY_ROLE = stringPreferencesKey("role")
        private val KEY_BASE_URL = stringPreferencesKey("base_url")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        val encryptedToken = prefs[KEY_TOKEN].orEmpty()
        val token = if (encryptedToken.isNotBlank()) CryptoHelper.decrypt(encryptedToken) else ""
        val roleStr = prefs[KEY_ROLE]
        val role = roleStr?.let { runCatching { Role.valueOf(it) }.getOrNull() }
        UserSession(
            token = token,
            userId = prefs[KEY_USER_ID] ?: 0L,
            fullName = prefs[KEY_FULL_NAME].orEmpty(),
            email = prefs[KEY_EMAIL].orEmpty(),
            phone = prefs[KEY_PHONE].orEmpty(),
            role = role
        )
    }

    val baseUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BASE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE_URL
    }

    suspend fun saveSession(auth: AuthResponse, emailFallback: String = "") {
        val encrypted = CryptoHelper.encrypt(auth.token)
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = encrypted
            prefs[KEY_USER_ID] = auth.userId
            prefs[KEY_FULL_NAME] = auth.fullName
            prefs[KEY_EMAIL] = auth.email ?: emailFallback
            prefs[KEY_PHONE] = auth.phone.orEmpty()
            prefs[KEY_ROLE] = auth.role.name
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_FULL_NAME)
            prefs.remove(KEY_EMAIL)
            prefs.remove(KEY_PHONE)
            prefs.remove(KEY_ROLE)
        }
    }

    suspend fun saveBaseUrl(url: String) {
        val normalized = if (url.endsWith("/")) url else "$url/"
        context.dataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = normalized
        }
    }

    suspend fun getBaseUrlOnce(): String = baseUrlFlow.first()

    suspend fun getTokenOnce(): String = sessionFlow.first().token
}
