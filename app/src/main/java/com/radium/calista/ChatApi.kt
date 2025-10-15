package com.radium.calista

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Modelo da requisição
data class ChatRequest(
    val model: String,
    val messages: List<Message>
)

data class Message(
    val role: String,
    val content: String
)

// Modelo da resposta
data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)

// Interface da API
interface ChatService {
    @Headers("Content-Type: application/json")
    @POST("api/chat") // ajuste conforme sua rota no Vercel
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse
}

// Função para criar o Retrofit
object RetrofitClient {
    private const val BASE_URL = "https://SEU_BACKEND.vercel.app/" // 🔴 troque pelo seu endpoint!

    val api: ChatService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatService::class.java)
    }
}
