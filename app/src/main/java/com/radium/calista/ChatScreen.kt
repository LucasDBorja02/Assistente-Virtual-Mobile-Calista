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
import com.radium.calista.network.classifyIntent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel = viewModel()) {

    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val messages by vm.messages.observeAsState(emptyList())

    val isSpotifyLogged = !SpotifyAuthManager.getAccessToken(context).isNullOrBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calista",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { vm.clearMessages() }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Limpar chat",
                            tint = Color(0xFF03DAC6)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D0D0D),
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
                .background(Color(0xFF0D0D0D))
        ) {

            // --------------------
            // BOTÃO SPOTIFY
            // --------------------
            if (!isSpotifyLogged) {
                Button(
                    onClick = { startSpotifyLogin(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1DB954),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Conectar Spotify")
                }
            }

            // --------------------
            // LISTA DE MENSAGENS
            // --------------------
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
                        horizontalArrangement =
                            if (isUser) Arrangement.End else Arrangement.Start
                    ) {

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 280.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    if (isUser) Color(0xFF8A2BE2)
                                    else Color(0xFF1E1E1E)
                            )
                        ) {
                            Text(
                                text = msg.content,
                                color =
                                    if (isUser) Color.White
                                    else Color(0xFFCCCCCC),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // --------------------
            // INDICADOR "digitando"
            // --------------------
            if (isLoading) {
                Text(
                    "Calista está digitando...",
                    color = Color(0xFF03DAC6),
                    modifier = Modifier.padding(8.dp)
                )
            }

            // --------------------
            // CAMPO DE TEXTO
            // --------------------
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

                        if (input.isBlank()) return@IconButton

                        val userText = input
                        input = ""
                        isLoading = true

                        scope.launch {

                            // 1) Identificar intenção
                            val params = classifyIntent(userText)
                            val handled = CommandManager.executeCommand(params, vm, context)

                            if (!handled) {

                                vm.addMessage("user", userText)
                                val userMessage = Message("user", userText)

                                try {

                                    val response = RetrofitClient.api.chat(
                                        ChatRequest(
                                            model = "gpt-4o-mini",
                                            messages =
                                                messages.map { Message(it.role, it.content) } +
                                                        userMessage
                                        )
                                    )

                                    val reply = response.choices.firstOrNull()?.message
                                    reply?.let { vm.addMessage(it.role, it.content) }

                                } catch (e: Exception) {
                                    vm.addMessage("system", "Erro: ${e.message}")
                                }
                            }

                            isLoading = false
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color(0xFF8A2BE2))
                }
            }
        }
    }
}


// ===========================================================
// SPOTIFY LOGIN
// ===========================================================
fun startSpotifyLogin(context: Context) {
    val clientId = "2906829f342742abbb40019c49278450"
    val redirectUri = "calista://callback"
    val scopes =
        "user-modify-playback-state user-read-playback-state user-read-currently-playing"

    val url = Uri.parse("https://accounts.spotify.com/authorize")
        .buildUpon()
        .appendQueryParameter("client_id", clientId)
        .appendQueryParameter("response_type", "code")
        .appendQueryParameter("redirect_uri", redirectUri)
        .appendQueryParameter("scope", scopes)
        .build()
        .toString()

    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
