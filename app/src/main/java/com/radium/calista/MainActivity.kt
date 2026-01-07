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
import androidx.core.content.ContextCompat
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.vector.ImageVector


class MainActivity : ComponentActivity() {

    // 🔮 Estado observado pela UI para abrir a tela da IA automaticamente
    private var openCalistaVoiceState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidThreeTen.init(this)

        // 🔔 Permissão de notificações (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
            }
        }

        // 🎤 Permissão de Microfone
        pedirPermissaoMicrofone()

        // Verifica se a Activity foi aberta pela wake-word
        if (intent?.getBooleanExtra("open_calista_voice", false) == true) {
            openCalistaVoiceState = true
        }

        setContent {
            CalistaTheme {
                AppContent(
                    onLoginSpotify = { startSpotifyLogin() },
                    isSpotifyLogged = SpotifyAuthManager.getAccessToken(this) != null,
                    openCalistaVoiceState = openCalistaVoiceState,
                    onConsumeOpenCalistaVoice = { openCalistaVoiceState = false }
                )
            }
        }
    }

    // ---------------------------------------------------------
    // 🔧 PERMISSÕES E SERVIÇO CALISTA
    // ---------------------------------------------------------

    private fun pedirPermissaoMicrofone() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        } else {
            iniciarWakeService()
        }
    }

    private fun iniciarWakeService() {
        val intent = Intent(this, CalistaWakeService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1) { // microfone
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarWakeService()
            } else {
                Toast.makeText(
                    this,
                    "A Calista precisa do microfone para funcionar.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ---------------------------------------------------------
    // 🎵 SPOTIFY LOGIN (MANTEVE INALTERADO)
    // ---------------------------------------------------------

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

    // 🔙 Callback do Spotify + callback da Calista via wake-word
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)

        // CALLBACK DO SPOTIFY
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
                        recreate()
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

        // CALLBACK DA WAKE-WORD "CALISTA"
        if (intent?.getBooleanExtra("open_calista_voice", false) == true) {
            openCalistaVoiceState = true
        }
    }
}

@Composable
fun AppContent(
    onLoginSpotify: () -> Unit,
    isSpotifyLogged: Boolean,
    openCalistaVoiceState: Boolean,
    onConsumeOpenCalistaVoice: () -> Unit
) {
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

    // 🟣 Se o serviço detectar "Calista", ABRIMOS a tela da IA aqui:
    LaunchedEffect(openCalistaVoiceState) {
        if (openCalistaVoiceState) {
            navController.navigate("calista_voice")
            onConsumeOpenCalistaVoice()
        }
    }

    Scaffold(
        bottomBar = {
            Column {
                if (!isSpotifyLogged) {
                    Button(
                        onClick = { onLoginSpotify() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1DB954),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Conectar Spotify")
                    }
                }

                // ⚓ Barra inferior (ATUALIZADA — moderna e roxa)
                Box(
                    modifier = Modifier
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            top = 6.dp,
                            bottom = WindowInsets.navigationBars
                                .asPaddingValues()
                                .calculateBottomPadding() + 8.dp
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF3A0A6A),
                                    Color(0xFF1E0633)
                                )
                            )
                        )
                        .shadow(
                            elevation = 12.dp,
                            spotColor = Color(0xFF8A2BE2),
                            ambientColor = Color(0xFF8A2BE2),
                            shape = RoundedCornerShape(28.dp)
                        )
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        modifier = Modifier.height(90.dp) // AUMENTEI A ALTURA PARA DAR ESPAÇO
                    ) {

                        @Composable
                        fun NavItem(
                            route: String,
                            icon: ImageVector,
                            label: String
                        ) {
                            val selected = currentRoute == route

                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigate(route) },
                                icon = {
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(top = 12.dp, bottom = 6.dp) // RESPIRO EXTRA
                                            .size(if (selected) 30.dp else 24.dp),
                                        tint = if (selected) Color(0xFFB57CFF) else Color(0x88FFFFFF)
                                    )
                                },
                                label = {
                                    if (selected) Text(label, color = Color.White)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = Color.White,
                                    indicatorColor = Color(0x33B57CFF),
                                    unselectedIconColor = Color(0x88FFFFFF)
                                )
                            )
                        }

                        NavItem("chat", Icons.Filled.Chat, "Chat")
                        NavItem("agenda", Icons.Filled.DateRange, "Agenda")
                        NavItem("notas", Icons.Filled.Note, "Notas")
                        NavItem("financas", Icons.Filled.AttachMoney, "Finanças")
                        NavItem("investimentos", Icons.Filled.TrendingUp, "Investimentos")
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

            // 🟣 Aqui adicionamos a nova tela de voz:
            composable("calista_voice") {
                CalistaVoiceScreen(navController)
            }
        }
    }
}
