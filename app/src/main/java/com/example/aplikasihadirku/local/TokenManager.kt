package com.example.aplikasihadirku.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "hadirku_session")

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: Int = 0,
    val namaLengkap: String = "",
    val email: String = "",
    val nimNidn: String = "",
    val prodi: String = "",
    val role: String = ""
) {
    val isLoggedIn: Boolean get() = accessToken.isNotBlank() && role.isNotBlank()
}

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_NAMA_LENGKAP = stringPreferencesKey("nama_lengkap")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_NIM_NIDN = stringPreferencesKey("nim_nidn")
        private val KEY_PRODI = stringPreferencesKey("prodi")
        private val KEY_ROLE = stringPreferencesKey("role")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS_TOKEN] ?: "",
            refreshToken = prefs[KEY_REFRESH_TOKEN] ?: "",
            userId = prefs[KEY_USER_ID] ?: 0,
            namaLengkap = prefs[KEY_NAMA_LENGKAP] ?: "",
            email = prefs[KEY_EMAIL] ?: "",
            nimNidn = prefs[KEY_NIM_NIDN] ?: "",
            prodi = prefs[KEY_PRODI] ?: "",
            role = prefs[KEY_ROLE] ?: ""
        )
    }

    suspend fun getAccessToken(): String? =
        context.dataStore.data.first()[KEY_ACCESS_TOKEN]?.takeIf { it.isNotBlank() }

    suspend fun getRefreshToken(): String? =
        context.dataStore.data.first()[KEY_REFRESH_TOKEN]?.takeIf { it.isNotBlank() }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: Int,
        namaLengkap: String,
        email: String,
        nimNidn: String,
        prodi: String?,
        role: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = userId
            prefs[KEY_NAMA_LENGKAP] = namaLengkap
            prefs[KEY_EMAIL] = email
            prefs[KEY_NIM_NIDN] = nimNidn
            prefs[KEY_PRODI] = prodi ?: ""
            prefs[KEY_ROLE] = role
        }
    }

    suspend fun updateAccessToken(newAccessToken: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = newAccessToken
        }
    }

    suspend fun updateProfileCache(
        namaLengkap: String,
        nimNidn: String,
        prodi: String?,
        email: String? = null,
        role: String? = null,
        userId: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NAMA_LENGKAP] = namaLengkap
            prefs[KEY_NIM_NIDN] = nimNidn
            prefs[KEY_PRODI] = prodi ?: ""
            if (!email.isNullOrBlank()) prefs[KEY_EMAIL] = email
            if (!role.isNullOrBlank()) prefs[KEY_ROLE] = role
            if (userId != null && userId > 0) prefs[KEY_USER_ID] = userId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}