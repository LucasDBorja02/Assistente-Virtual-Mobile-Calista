package com.radium.calista.network

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object SpotifyAuthManager {
    private const val CLIENT_ID = "2906829f342742abbb40019c49278450"
    private const val CLIENT_SECRET = "4b574502876e451c8c8938f80126fc7c"
    private const val REDIRECT_URI = "calista://callback" // mesmo cadastrado no Spotify Dev
    private const val PREFS_NAME = "spotify_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private val client = OkHttpClient()

    private fun saveTokens(context: Context, access: String, refresh: String?) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, access)
            if (!refresh.isNullOrEmpty()) {
                putString(KEY_REFRESH_TOKEN, refresh)
            }
            apply()
        }
    }

    fun getAccessToken(context: Context): String? {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    fun getRefreshToken(context: Context): String? {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_REFRESH_TOKEN, null)
    }

    // primeira vez: trocar authCode por tokens
    suspend fun fetchTokens(context: Context, authCode: String): Boolean = withContext(Dispatchers.IO) {
        val creds = "$CLIENT_ID:$CLIENT_SECRET"
        val basicAuth = "Basic " + Base64.encodeToString(creds.toByteArray(), Base64.NO_WRAP)

        val body = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("code", authCode)
            .add("redirect_uri", REDIRECT_URI)
            .build()

        val request = Request.Builder()
            .url("https://accounts.spotify.com/api/token")
            .addHeader("Authorization", basicAuth)
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val json = JSONObject(response.body?.string() ?: "")
                val access = json.getString("access_token")
                val refresh = json.optString("refresh_token", "")
                saveTokens(context, access, refresh)
                true
            } else {
                false
            }
        }
    }

    // renovar token
    suspend fun refreshAccessToken(context: Context): String? = withContext(Dispatchers.IO) {
        val refresh = getRefreshToken(context) ?: return@withContext null
        val creds = "$CLIENT_ID:$CLIENT_SECRET"
        val basicAuth = "Basic " + Base64.encodeToString(creds.toByteArray(), Base64.NO_WRAP)

        val body = FormBody.Builder()
            .add("grant_type", "refresh_token")
            .add("refresh_token", refresh)
            .build()

        val request = Request.Builder()
            .url("https://accounts.spotify.com/api/token")
            .addHeader("Authorization", basicAuth)
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                val json = JSONObject(response.body?.string() ?: "")
                val access = json.getString("access_token")
                saveTokens(context, access, refresh)
                access
            } else {
                null
            }
        }
    }
}
