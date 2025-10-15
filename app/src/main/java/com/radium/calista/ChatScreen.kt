package com.radium.calista

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.livedata.observeAsState
import com.radium.calista.network.ChatRequest
import com.radium.calista.network.Message
import com.radium.calista.network.RetrofitClient
import com.radium.calista.viewmodel.ChatViewModel
import com.radium.calista.commands.CommandManager
import com.radium.calista.network.SpotifyAuthManager
import com.radium.calista.network.classifyIntent // ✅ import correto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel = viewModel()) {
    var input by remember { mutableStateOf("") }
    val messages by vm.messages.observeAsState(emptyList())
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // ✅ Corrigido: checa se o token é nulo OU vazio
    val isSpotifyLogged = !SpotifyAuthManager.getAccessToken(context).isNullOrBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Calista",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { vm.clearMessages() }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Limpar",
                            tint = Color(0xFF03DAC6) // aqua
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D0D0D), // fundo preto
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0D0D0D)) // fundo do chat preto
        ) {
            // 👉 Botão de login Spotify (aparece se não estiver logado)
            if (!isSpotifyLogged) {
                Button(
                    onClick = { startSpotifyLogin(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1DB954), // verde Spotify
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Conectar Spotify")
                }
            }

            // Lista de mensagens
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                reverseLayout = true
            ) {
                items(messages.reversed()) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 280.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) Color(0xFF8A2BE2) // roxo
                                else Color(0xFF1E1E1E) // bolha do bot
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isUser) Color.White else Color(0xFFCCCCCC),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Indicador de carregamento
            if (isLoading) {
                Text(
                    "Calista está digitando...",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF03DAC6),
                    modifier = Modifier.padding(8.dp)
                )
            }

            // Caixa de input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1A1A1A)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escreva algo...", color = Color.Gray) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF8A2BE2),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            val userText = input
                            input = ""
                            isLoading = true

                            scope.launch {
                                val params = classifyIntent(userText) // ✅ agora funciona
                                val handled = CommandManager.executeCommand(params, vm, context)

                                if (!handled) {
                                    vm.addMessage("user", userText)
                                    val userMessage = Message("user", userText)

                                    try {
                                        val response = RetrofitClient.api.chat(
                                            ChatRequest(
                                                model = "openai/gpt-4o-mini",
                                                messages = messages.map { Message(it.role, it.content) } + userMessage
                                            )
                                        )
                                        val reply = response.choices.firstOrNull()?.message
                                        reply?.let { safeMsg ->
                                            vm.addMessage(safeMsg.role, safeMsg.content)
                                        }
                                    } catch (e: Exception) {
                                        vm.addMessage("system", "Erro: ${e.message}")
                                    } finally {
                                        isLoading = false
                                    }
                                } else {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Enviar",
                        tint = Color(0xFF8A2BE2)
                    )
                }
            }
        }
    }
}

// 👉 Função para abrir o login do Spotify
fun startSpotifyLogin(context: Context) {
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
}
