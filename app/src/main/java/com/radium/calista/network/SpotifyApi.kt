package com.radium.calista.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

// ✅ Classe para o corpo da requisição do play
data class PlayRequest(
    val uris: List<String>? = null
)

interface SpotifyApi {

    // 🔍 Buscar música
    @GET("v1/search")
    suspend fun searchTrack(
        @Header("Authorization") auth: String,
        @Query("q") query: String,
        @Query("type") type: String = "track",
        @Query("limit") limit: Int = 1
    ): Response<SearchResponse>

    // ▶️ Tocar música (ou retomar se body vazio)
    @PUT("v1/me/player/play")
    suspend fun playTrack(
        @Header("Authorization") auth: String,
        @Body body: PlayRequest = PlayRequest()
    ): Response<Void>

    // ⏭️ Próxima música
    @POST("v1/me/player/next")
    suspend fun nextTrack(
        @Header("Authorization") auth: String
    ): Response<Void>

    // ⏮️ Música anterior
    @POST("v1/me/player/previous")
    suspend fun previousTrack(
        @Header("Authorization") auth: String
    ): Response<Void>

    // ⏸️ Pausar música
    @PUT("v1/me/player/pause")
    suspend fun pauseTrack(
        @Header("Authorization") auth: String
    ): Response<Void>
}
