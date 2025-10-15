package com.radium.calista.network

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

// ----------- MODELOS DE REQUISIÇÃO E RESPOSTA -----------

data class Message(
    val role: String,
    val content: String
)

data class ChatRequest(
    val model: String,
    val messages: List<Message>
)

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val index: Int,
    val message: Message,
    val finish_reason: String?
)

// ----------- API -----------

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

// ----------- RETROFIT CLIENT -----------

object RetrofitClient {
    private const val BASE_URL = "https://openrouter.ai/api/v1/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    val api: OpenRouterApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenRouterApi::class.java)
}
