package com.radium.calista.network

import org.json.JSONObject

suspend fun classifyIntent(userText: String): Map<String, String> {
    return try {
        val response = RetrofitClient.api.chat(
            ChatRequest(
                model = "openai/gpt-4o-mini",
                messages = listOf(
                    Message("system", """
                        Você é um classificador de comandos para um assistente virtual.
                        Analise o texto do usuário e responda SOMENTE em JSON, no formato:

                        {
                          "intent": "whatsapp" | "spotify" | "login_spotify" | "abrir_app" | "nenhum",
                          "contact": "nome do contato ou vazio",
                          "message": "mensagem a enviar ou vazio",
                          "song": "nome da música ou vazio",
                          "action": "play" | "pause" | "resume" | "next" | "previous" | "",
                          "app": "nome do aplicativo ou vazio"
                        }

                        Regras:
                        - Se for sobre WhatsApp → "intent": "whatsapp", preencha contact/message.
                        - Se o usuário escrever "login musica" → "intent": "login_spotify".
                        - Se for sobre Spotify → "intent": "spotify".
                          - "song" = nome da música (se houver).
                          - "action" = pause/resume/next/previous/play conforme pedido.
                          - Se o usuário só disser "tocar música X", considere action="play".
                          - Se disser "continuar", "voltar", "pausar", "próxima", adapte a action.
                        - Se o usuário pedir para abrir algum app (ex: "abrir YouTube", "abrir Instagram") → "intent": "abrir_app", preencha "app".
                        - Caso não seja comando → "intent": "nenhum".
                    """.trimIndent()),
                    Message("user", userText)
                )
            )
        )

        val raw = response.choices.firstOrNull()?.message?.content?.trim()
            ?: """{"intent":"nenhum"}"""
        val json = JSONObject(raw)

        mapOf(
            "intent" to json.optString("intent", "nenhum"),
            "contact" to json.optString("contact", ""),
            "message" to json.optString("message", ""),
            "song" to json.optString("song", ""),
            "action" to json.optString("action", ""),
            "app" to json.optString("app", "")
        )
    } catch (e: Exception) {
        mapOf("intent" to "nenhum")
    }
}
