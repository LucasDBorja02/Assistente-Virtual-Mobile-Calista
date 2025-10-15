package com.radium.calista.commands

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.radium.calista.viewmodel.ChatViewModel
import com.radium.calista.network.SpotifyClient
import com.radium.calista.network.SpotifyAuthManager
import com.radium.calista.network.PlayRequest
import com.radium.calista.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

object CommandManager {

    suspend fun executeCommand(
        params: Map<String, String>,
        vm: ChatViewModel,
        context: Context
    ): Boolean {
        val db = AppDatabase.getDatabase(context)

        // 🔑 Função auxiliar para validar token
        suspend fun getValidToken(): String? {
            var token = SpotifyAuthManager.getAccessToken(context)
            if (token.isNullOrBlank()) {
                token = SpotifyAuthManager.refreshAccessToken(context)
            }
            return token?.let { "Bearer $it" }
        }

        // 🔎 Função auxiliar para executar ação no Spotify com checagem de status
        suspend fun safeSpotifyCall(
            vm: ChatViewModel,
            context: Context,
            call: suspend (String) -> retrofit2.Response<Void>,
            successMsg: String
        ) {
            var authHeader = getValidToken()
            if (authHeader == null) {
                vm.addMessage("system", "Você precisa conectar ao Spotify primeiro 🎧 (diga: *login musica*)")
                return
            }

            var response = withContext(Dispatchers.IO) { call(authHeader!!) }
            if (response.code() == 401) {
                authHeader = SpotifyAuthManager.refreshAccessToken(context)?.let { "Bearer $it" }
                if (authHeader != null) {
                    response = withContext(Dispatchers.IO) { call(authHeader!!) }
                }
            }

            if (response.isSuccessful) {
                vm.addMessage("system", successMsg)
            } else {
                vm.addMessage("system", "⚠️ Falha ao executar no Spotify (erro ${response.code()})")
            }
        }


        return when (params["intent"]?.lowercase()) {

            // --- 📅 Agenda ---
            "criar_evento" -> {
                val evento = EventoEntity(
                    titulo = params["titulo"] ?: "Evento",
                    descricao = params["descricao"],
                    data = params["data"]?.let { LocalDate.parse(it) } ?: LocalDate.now(),
                    hora = params["hora"]?.let { LocalTime.parse(it) },
                    urgencia = params["urgencia"] ?: "NORMAL"
                )
                db.eventoDao().insert(evento)
                vm.addMessage("system", "📅 Evento criado: ${evento.titulo} em ${evento.data} ${evento.hora ?: ""}")
                true
            }

            "editar_evento" -> {
                val evento = EventoEntity(
                    id = params["id"]?.toIntOrNull() ?: 0,
                    titulo = params["titulo"] ?: "Evento",
                    descricao = params["descricao"],
                    data = params["data"]?.let { LocalDate.parse(it) } ?: LocalDate.now(),
                    hora = params["hora"]?.let { LocalTime.parse(it) },
                    urgencia = params["urgencia"] ?: "NORMAL"
                )
                db.eventoDao().update(evento)
                vm.addMessage("system", "✏️ Evento atualizado: ${evento.titulo}")
                true
            }

            "remover_evento" -> {
                val id = params["id"]?.toIntOrNull()
                if (id != null) {
                    val evento = EventoEntity(id, "", null, LocalDate.now(), null, "NORMAL")
                    db.eventoDao().delete(evento)
                    vm.addMessage("system", "🗑️ Evento removido (id=$id)")
                } else {
                    vm.addMessage("system", "⚠️ Não foi possível remover: ID não informado")
                }
                true
            }

            // --- 📝 Notas ---
            "criar_nota" -> {
                val nota = NotaEntity(
                    titulo = params["titulo"] ?: "Nota",
                    conteudo = params["conteudo"],
                    midias = emptyList(),
                    desenho = null
                )
                db.notaDao().insert(nota)
                vm.addMessage("system", "📝 Nota criada: ${nota.titulo}")
                true
            }

            "editar_nota" -> {
                val nota = NotaEntity(
                    id = params["id"]?.toIntOrNull() ?: 0,
                    titulo = params["titulo"] ?: "Nota",
                    conteudo = params["conteudo"],
                    midias = emptyList(),
                    desenho = null
                )
                db.notaDao().update(nota)
                vm.addMessage("system", "✏️ Nota editada: ${nota.titulo}")
                true
            }

            "remover_nota" -> {
                val id = params["id"]?.toIntOrNull()
                if (id != null) {
                    val nota = NotaEntity(id, "", null, emptyList(), null)
                    db.notaDao().delete(nota)
                    vm.addMessage("system", "🗑️ Nota removida (id=$id)")
                } else {
                    vm.addMessage("system", "⚠️ Não foi possível remover: ID não informado")
                }
                true
            }

            // --- 💰 Finanças ---
            "registrar_entrada" -> {
                val finance = FinanceEntity(
                    descricao = params["descricao"] ?: "Entrada",
                    valor = params["valor"]?.toDoubleOrNull() ?: 0.0,
                    tipo = "entrada",
                    categoria = params["categoria"] ?: "Outros",
                    timestamp = System.currentTimeMillis()
                )
                db.financeDao().insert(finance)
                vm.addMessage("system", "💰 Entrada registrada: R$${finance.valor} em ${finance.categoria}")
                true
            }

            "registrar_saida" -> {
                val finance = FinanceEntity(
                    descricao = params["descricao"] ?: "Saída",
                    valor = params["valor"]?.toDoubleOrNull() ?: 0.0,
                    tipo = "saida",
                    categoria = params["categoria"] ?: "Outros",
                    timestamp = System.currentTimeMillis()
                )
                db.financeDao().insert(finance)
                vm.addMessage("system", "💸 Saída registrada: R$${finance.valor} em ${finance.categoria}")
                true
            }

            // --- 📈 Investimentos ---
            "registrar_investimento" -> {
                val investment = InvestmentEntity(
                    titulo = params["titulo"] ?: "Investimento",
                    valor = params["valor"]?.toDoubleOrNull() ?: 0.0,
                    dataAplicacao = params["dataAplicacao"] ?: LocalDate.now().toString(),
                    dataLucro = params["dataLucro"],
                    lucroPrevisto = params["lucroPrevisto"]?.toDoubleOrNull(),
                    finalizado = false
                )
                db.investmentDao().insert(investment)
                vm.addMessage("system", "📈 Investimento registrado: ${investment.titulo} - R$${investment.valor}")
                true
            }

            "finalizar_investimento" -> {
                val id = params["id"]?.toIntOrNull()
                if (id != null) {
                    val investimentos = db.investmentDao().getInvestmentsNow()
                    val investimento = investimentos.find { it.id == id }
                    if (investimento != null) {
                        val atualizado = investimento.copy(
                            dataLucro = params["dataLucro"] ?: LocalDate.now().toString(),
                            finalizado = true
                        )
                        db.investmentDao().update(atualizado)
                        vm.addMessage("system", "✅ Investimento finalizado: ${atualizado.titulo}")
                    } else {
                        vm.addMessage("system", "⚠️ Investimento não encontrado (id=$id)")
                    }
                } else {
                    vm.addMessage("system", "⚠️ Não foi possível finalizar: ID não informado")
                }
                true
            }

            // --- 🔑 Login Spotify ---
            "login_spotify" -> {
                val clientId = "2906829f342742abbb40019c49278450"
                val redirectUri = "calista://callback"
                val scopes = "user-modify-playback-state user-read-playback-state user-read-currently-playing"

                val url = Uri.parse("https://accounts.spotify.com/authorize")
                    .buildUpon()
                    .appendQueryParameter("client_id", clientId)
                    .appendQueryParameter("response_type", "code")
                    .appendQueryParameter("redirect_uri", redirectUri)
                    .appendQueryParameter("scope", scopes)
                    .build()
                    .toString()

                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)

                vm.addMessage("system", "🔑 Abrindo login do Spotify...")
                true
            }

            // --- 🎶 Spotify ---
            "spotify" -> {
                val musica = params["song"] ?: ""
                val action = params["action"]?.lowercase() ?: "play"

                try {
                    var authHeader = getValidToken()
                    if (authHeader == null) {
                        vm.addMessage("system", "Você precisa conectar ao Spotify primeiro 🎧 (diga: *login musica*)")
                        return true
                    }

                    when (action) {
                        "play" -> {
                            if (musica.isNotBlank()) {
                                var searchResponse = withContext(Dispatchers.IO) {
                                    SpotifyClient.api.searchTrack(authHeader!!, musica)
                                }

                                if (searchResponse.code() == 401) {
                                    authHeader = SpotifyAuthManager.refreshAccessToken(context)?.let { "Bearer $it" }
                                    if (authHeader != null) {
                                        searchResponse = withContext(Dispatchers.IO) {
                                            SpotifyClient.api.searchTrack(authHeader!!, musica)
                                        }
                                    }
                                }

                                if (searchResponse.isSuccessful) {
                                    val track = searchResponse.body()?.tracks?.items?.firstOrNull()
                                    if (track != null) {
                                        val trackUri = track.uri
                                        val playResp = withContext(Dispatchers.IO) {
                                            SpotifyClient.api.playTrack(authHeader!!, PlayRequest(listOf(trackUri)))
                                        }
                                        if (playResp.isSuccessful) {
                                            val artista = track.artists.joinToString { it.name }
                                            vm.addMessage("system", "Tocando 🎶 ${track.name} - $artista no Spotify")
                                        } else {
                                            vm.addMessage("system", "⚠️ Falha ao tocar música (erro ${playResp.code()})")
                                        }
                                    } else {
                                        vm.addMessage("system", "Não encontrei a música '$musica' no Spotify 😢")
                                    }
                                } else {
                                    vm.addMessage("system", "Erro ao buscar música: ${searchResponse.code()}")
                                }
                            } else {
                                vm.addMessage("system", "Diga o nome da música para tocar 🎶")
                            }
                        }

                        "next" -> {
                            safeSpotifyCall(vm, context, { SpotifyClient.api.nextTrack(it) }, "⏭️ Próxima música")
                        }

                        "previous" -> {
                            safeSpotifyCall(vm, context, { SpotifyClient.api.previousTrack(it) }, "⏮️ Música anterior")
                        }

                        "pause" -> {
                            safeSpotifyCall(vm, context, { SpotifyClient.api.pauseTrack(it) }, "⏸️ Música pausada")
                        }

                        "resume" -> {
                            safeSpotifyCall(vm, context, { SpotifyClient.api.playTrack(it, PlayRequest()) }, "▶️ Música retomada")
                        }

                        else -> {
                            vm.addMessage("system", "Ação desconhecida no Spotify: $action")
                        }
                    }
                } catch (e: Exception) {
                    vm.addMessage("system", "Erro ao controlar Spotify: ${e.message}")
                }
                true
            }

            else -> false
        }
    }
}
