package com.radium.calista.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import com.radium.calista.data.*
import com.radium.calista.commands.CommandManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getDatabase(app).chatMessageDao()
    val messages: LiveData<List<ChatMessageEntity>> = dao.getMessages().asLiveData()

    fun addMessage(role: String, content: String) {
        viewModelScope.launch {
            dao.insert(
                ChatMessageEntity(
                    role = role,
                    content = content,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun clearMessages() {
        viewModelScope.launch { dao.clearAll() }
    }

    /**
     * Envia a mensagem para IA e também classifica a intenção.
     */
    fun processMessage(userMessage: String, context: Context) {
        viewModelScope.launch {
            // Salva mensagem do usuário no histórico
            addMessage("user", userMessage)

            // 1️⃣ Prompt de classificação (few-shot + input do usuário)
            val classificationPrompt = """
            ${loadClassificationPrompt(context)}
            
            Usuário: "$userMessage"
            Responda somente com um objeto JSON.
            Nada além de JSON.
            """.trimIndent()

            // 2️⃣ Chamada para IA
            val classificacaoRaw = withContext(Dispatchers.IO) {
                callOpenRouterApi(
                    prompt = classificationPrompt,
                    endpoint = "https://openrouter.ai/api/v1/chat/completions"
                )
            }

            // 3️⃣ Extrair apenas JSON válido
            val classificacaoJson = extractJson(classificacaoRaw)

            try {
                val json = JSONObject(classificacaoJson)
                val intent = json.optString("intent", null)
                val params = mutableMapOf<String, String>()
                val paramsJson = json.optJSONObject("params")
                paramsJson?.keys()?.forEach { key -> params[key] = paramsJson.getString(key) }

                if (!intent.isNullOrBlank() && intent != "null") {
                    params["intent"] = intent
                    val executado = CommandManager.executeCommand(params, this@ChatViewModel, context)
                    if (!executado) {
                        addMessage("system", "⚠️ Não consegui executar a ação para: $intent")
                    }
                } else {
                    addMessage("system", "⚠️ Não consegui entender a intenção.")
                }
            } catch (e: Exception) {
                addMessage("system", "Erro ao interpretar classificação: ${e.message}")
            }
        }
    }

    /**
     * Extrai apenas o primeiro objeto JSON válido de uma string
     */
    private fun extractJson(text: String): String {
        // Remove blocos markdown como ```json ... ```
        val cleaned = text
            .replace("```json", "")
            .replace("```", "")
            .trim()

        // Pega o primeiro objeto JSON válido
        val regex = "\\{(?:[^{}]|\\{[^{}]*\\})*\\}".toRegex(RegexOption.DOT_MATCHES_ALL)
        val match = regex.find(cleaned)
        return match?.value ?: """{ "intent": null, "params": {} }"""
    }

    /**
     * Lê o arquivo classification.md da pasta /assets/prompts
     */
    private fun loadClassificationPrompt(context: Context): String {
        return try {
            context.assets.open("prompts/classification.md")
                .bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            val file = File(context.filesDir, "prompts/classification.md")
            if (file.exists()) file.readText() else ""
        }
    }

    /**
     * Chamada simples ao OpenRouter
     */
    private fun callOpenRouterApi(prompt: String, endpoint: String): String {
        val apiKey = "COLOQUE_SUA_API_KEY_AQUI"
        val url = URL(endpoint)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
            doOutput = true
        }

        val body = """
            {
              "model": "gpt-4o-mini",
              "messages": [
                {"role": "user", "content": ${JSONObject.quote(prompt)}}
              ]
            }
        """.trimIndent()

        connection.outputStream.use { it.write(body.toByteArray()) }
        val response = connection.inputStream.bufferedReader().readText()

        return try {
            val json = JSONObject(response)
            json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        } catch (e: Exception) {
            ""
        }
    }
}
