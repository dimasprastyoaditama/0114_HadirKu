package com.example.aplikasihadirku.apiservice

import com.example.aplikasihadirku.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val baseUrl: String
) : Authenticator {

    private val refreshClient = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/api/auth/login") ||
            path.endsWith("/api/auth/register") ||
            path.endsWith("/api/auth/refresh")
        ) {
            return null
        }

        synchronized(this) {
            val currentAccessToken = runBlocking { tokenManager.getAccessToken() }
            val requestAuthHeader = response.request.header("Authorization")

            if (!currentAccessToken.isNullOrBlank() &&
                requestAuthHeader != null &&
                requestAuthHeader != "Bearer $currentAccessToken"
            ) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenManager.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.clearSession() }
                return null
            }

            val newAccessToken = requestNewAccessToken(refreshToken)
            return if (!newAccessToken.isNullOrBlank()) {
                runBlocking { tokenManager.updateAccessToken(newAccessToken) }
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } else {
                runBlocking { tokenManager.clearSession() }
                null
            }
        }
    }

    private fun requestNewAccessToken(refreshToken: String): String? {
        return try {
            val jsonBody = JSONObject().apply {
                put("refresh_token", refreshToken)
            }.toString()

            val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
            val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

            val refreshRequest = Request.Builder()
                .url("${normalizedBase}api/auth/refresh")
                .post(body)
                .header("Accept", "application/json")
                .build()

            refreshClient.newCall(refreshRequest).execute().use { refreshResponse ->
                if (!refreshResponse.isSuccessful) return null
                val responseString = refreshResponse.body?.string() ?: return null
                val rootJson = JSONObject(responseString)
                val dataObj = rootJson.optJSONObject("data")
                dataObj?.optString("access_token")?.takeIf { it.isNotBlank() }
                    ?: rootJson.optString("access_token").takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}