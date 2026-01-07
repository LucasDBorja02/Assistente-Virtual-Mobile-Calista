package com.radium.calista.network

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

// -------- MODELOS --------

data class Message(
    val role: String,
    val content: String
)

data class ChatRequest(
    val model: String,
    val messages: List<Message>
)

data class Choice(
    val index: Int,
    val message: Message,
    val finish_reason: String?
)

data class ChatResponse(
    val choices: List<Choice>
)

// -------- API --------

interface OpenRouterApi {

    @Headers(
        "Content-Type: application/json",
        "Authorization: Bearer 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",
        "HTTP-Referer: https://calista.app",
        "X-Title: Calista"
    )
    @POST("chat/completions")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}

// -------- RETROFIT CLIENT --------

object RetrofitClient {

    private const val BASE_URL = "https://openrouter.ai/api/v1/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    val api: OpenRouterApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenRouterApi::class.java)
}
