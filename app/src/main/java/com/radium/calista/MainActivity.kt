package com.radium.calista

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.jakewharton.threetenabp.AndroidThreeTen
import com.radium.calista.network.SpotifyAuthManager
import com.radium.calista.ui.FinanceScreen
import com.radium.calista.InvestmentScreen
import com.radium.calista.ui.theme.CalistaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidThreeTen.init(this)

        // 🔔 Permissão de notificações (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
            }
        }

        setContent {
            CalistaTheme {
                AppContent(
                    onLoginSpotify = { startSpotifyLogin() },
                    isSpotifyLogged = SpotifyAuthManager.getAccessToken(this) != null
                )
            }
        }
    }

    private fun startSpotifyLogin() {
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

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    // 🔙 Captura callback do Spotify (auth_code)
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val uri = intent?.data

        if (uri != null && uri.scheme == "calista" && uri.host == "callback") {
            val code = uri.getQueryParameter("code")
            if (code != null) {
                lifecycleScope.launch {
                    val ok = SpotifyAuthManager.fetchTokens(this@MainActivity, code)
                    if (ok) {
                        Toast.makeText(
                            this@MainActivity,
                            "Spotify conectado com sucesso! 🎶",
                            Toast.LENGTH_LONG
                        ).show()
                        recreate() // 🔄 recria a activity → força recomposição do botão
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Erro ao conectar Spotify",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }
}

@Composable
fun AppContent(onLoginSpotify: () -> Unit, isSpotifyLogged: Boolean) {
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = false
    val backgroundColor = MaterialTheme.colorScheme.background

    LaunchedEffect(systemUiController, backgroundColor, useDarkIcons) {
        systemUiController.setSystemBarsColor(
            color = backgroundColor,
            darkIcons = useDarkIcons
        )
    }

    val navController = rememberNavController()
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route

    Scaffold(
        bottomBar = {
            Column {
                // 👉 Botão de login Spotify (só aparece se não estiver logado)
                if (!isSpotifyLogged) {
                    Button(
                        onClick = { onLoginSpotify() },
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

                // 👉 Barra de navegação inferior
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A1A1A), Color(0xFF0D0D0D))
                            )
                        )
                        .shadow(6.dp, RoundedCornerShape(20.dp))
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = currentRoute == "chat",
                            onClick = { navController.navigate("chat") },
                            label = { if (currentRoute == "chat") Text("Chat", color = Color.White) },
                            icon = {
                                Icon(
                                    Icons.Filled.Chat,
                                    contentDescription = null,
                                    tint = if (currentRoute == "chat") Color(0xFF8A2BE2) else Color.Gray
                                )
                            }
                        )
                        NavigationBarItem(
                            selected = currentRoute == "agenda",
                            onClick = { navController.navigate("agenda") },
                            label = { if (currentRoute == "agenda") Text("Agenda", color = Color.White) },
                            icon = {
                                Icon(
                                    Icons.Filled.DateRange,
                                    contentDescription = null,
                                    tint = if (currentRoute == "agenda") Color(0xFF03DAC6) else Color.Gray
                                )
                            }
                        )
                        NavigationBarItem(
                            selected = currentRoute == "notas",
                            onClick = { navController.navigate("notas") },
                            label = { if (currentRoute == "notas") Text("Notas", color = Color.White) },
                            icon = {
                                Icon(
                                    Icons.Filled.Note,
                                    contentDescription = null,
                                    tint = if (currentRoute == "notas") Color(0xFFFFC107) else Color.Gray
                                )
                            }
                        )
                        NavigationBarItem(
                            selected = currentRoute == "financas",
                            onClick = { navController.navigate("financas") },
                            label = { if (currentRoute == "financas") Text("Finanças", color = Color.White) },
                            icon = {
                                Icon(
                                    Icons.Filled.AttachMoney,
                                    contentDescription = null,
                                    tint = if (currentRoute == "financas") Color(0xFF4CAF50) else Color.Gray
                                )
                            }
                        )
                        NavigationBarItem(
                            selected = currentRoute == "investimentos",
                            onClick = { navController.navigate("investimentos") },
                            label = { if (currentRoute == "investimentos") Text("Investimentos", color = Color.White) },
                            icon = {
                                Icon(
                                    Icons.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = if (currentRoute == "investimentos") Color(0xFF2196F3) else Color.Gray
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "chat",
            modifier = Modifier.padding(padding)
        ) {
            composable("chat") { ChatScreen() }
            composable("agenda") { AgendaScreen() }
            composable("notas") { NotepadScreen() }
            composable("financas") { FinanceScreen() }
            composable("investimentos") { InvestmentScreen() }
        }
    }
}
