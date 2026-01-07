package com.radium.calista

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import android.content.Context

import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text

import androidx.compose.animation.core.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONObject

import java.util.Locale
import kotlin.math.*


private val client = OkHttpClient()
private const val BACKEND_URL = "https://calista-backend.vercel.app/api/chat"


// -------------------------------------------------------------
data class MensagemVoz(
    val id: String,
    val de: String,
    val texto: String
)


// -------------------------------------------------------------
private suspend fun perguntarCalistaIa(texto: String): String =
    withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply { put("text", texto) }

            val body = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                json.toString()
            )

            val request = Request.Builder().url(BACKEND_URL).post(body).build()
            val response = client.newCall(request).execute()
            val raw = response.body?.string() ?: ""

            if (!response.isSuccessful)
                return@withContext "Erro ${response.code}, tente novamente."

            JSONObject(raw).optString("reply", "Não consegui responder.")
        } catch (e: Exception) {
            Log.e("CalistaVoice", "ERRO: ${e.message}")
            "Erro temporário. Pode repetir?"
        }
    }


// -------------------------------------------------------------
@Composable
fun CalistaVoiceScreen(navController: NavHostController) {

    val context = LocalContext.current
    val density = LocalDensity.current  // ✔ CORRIGIDO

    val scope = rememberCoroutineScope()

    var mensagens by remember { mutableStateOf(listOf<MensagemVoz>()) }
    var ouvindo by remember { mutableStateOf(false) }
    var pensando by remember { mutableStateOf(false) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }


    // ---------------------------------------------------------
    // 🔥 ANIMAÇÕES
    // ---------------------------------------------------------
    val transition = rememberInfiniteTransition()

    val pulse by transition.animateFloat(
        0.92f, 1.10f,
        infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse)
    )

    val irisRotation by transition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(8000, easing = LinearEasing))
    )

    val fractalRotation by transition.animateFloat(
        0f, -360f,
        infiniteRepeatable(tween(12000, easing = LinearEasing))
    )

    val gravityWave by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse)
    )


    // ---------------------------------------------------------
    // WAKE WORD
    // ---------------------------------------------------------
    LaunchedEffect(Unit) { context.sendServiceCmd("PAUSE_WAKE") }
    DisposableEffect(Unit) {
        onDispose {
            context.sendServiceCmd("RESUME_WAKE")
            tts?.shutdown()
            speechRecognizer?.destroy()
        }
    }


    // ---------------------------------------------------------
    // TTS
    // ---------------------------------------------------------
    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) {
            if (it == TextToSpeech.SUCCESS) {
                tts!!.language = Locale("pt", "BR")
                val intro = "Olá. Estou ativa e observando."
                mensagens += MensagemVoz("c0", "CALISTA", intro)
                tts!!.speak(intro, TextToSpeech.QUEUE_FLUSH, null, "start")
            }
        }

        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        }
    }


    // ---------------------------------------------------------
    fun falarCalista(txt: String) {
        mensagens += MensagemVoz("c${System.currentTimeMillis()}", "CALISTA", txt)
        tts?.speak(txt, TextToSpeech.QUEUE_ADD, null, null)
    }


    // ---------------------------------------------------------
    fun iniciarEscuta() {

        val sr = speechRecognizer ?: return

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
        }

        sr.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(b: Bundle?) { ouvindo = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(dB: Float) {}
            override fun onBufferReceived(p: ByteArray?) {}
            override fun onEndOfSpeech() { ouvindo = false }
            override fun onError(e: Int) { ouvindo = false }

            override fun onResults(bundle: Bundle?) {

                ouvindo = false
                val texto = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.joinToString(" ") ?: return

                mensagens += MensagemVoz("u${System.currentTimeMillis()}", "USUARIO", texto)

                scope.launch {
                    pensando = true
                    val resp = perguntarCalistaIa(texto)
                    pensando = false
                    falarCalista(resp)
                }
            }

            override fun onPartialResults(p: Bundle?) {}
            override fun onEvent(i: Int, b: Bundle?) {}
        })

        sr.startListening(intent)
    }


    // ---------------------------------------------------------
    // UI COMPLETA
    // ---------------------------------------------------------
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(listOf(Color(0xFF240046), Color(0xFF050012)))
            )
            .padding(16.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // HEADER ---------------------------------------------------
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Text(
                    "CALISTA • SINGULARITY",
                    color = Color(0xFFEFD6FF),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    when {
                        ouvindo -> "Ouvindo você…"
                        pensando -> "Processando pensamento…"
                        else -> "Toque no núcleo"
                    },
                    color = Color(0xFFD8BAFF),
                    fontSize = 14.sp
                )
            }


            // ============================================================
            // 🔮 HOLOGRAMA — OLHO ORACLE
            // ============================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
                contentAlignment = Alignment.Center
            ) {

                val voiceEnergy = if (ouvindo) 1.25f else 1f

                // HALO ---------------------------------------------------
                Box(
                    modifier = Modifier
                        .size(340.dp)
                        .blur(85.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFB66CFF).copy(alpha = 0.35f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )


                // 🌪 ORBITAIS (CORRIGIDOS)
                repeat(14) { i ->

                    val angle by transition.animateFloat(
                        0f, 360f,
                        infiniteRepeatable(
                            tween(4500 + i * 400, easing = LinearEasing)
                        )
                    )

                    val baseRadius = 120.dp
                    val radiusPx = with(density) { baseRadius.toPx() }  // ✔ CORRIGIDO

                    val wave = (0.8f + 0.25f * sin(gravityWave * PI).toFloat())
                    val finalRadius = radiusPx * wave               // ✔ CORRIGIDO

                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .graphicsLayer {

                                translationX = (finalRadius *
                                        cos(Math.toRadians(angle.toDouble()))).toFloat() // ✔
                                translationY = (finalRadius *
                                        sin(Math.toRadians(angle.toDouble()))).toFloat() // ✔
                            }
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White, Color(0xFFD08BFF), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                }


                // ANEL EXTERNO -------------------------------------------
                Box(
                    modifier = Modifier
                        .size((260 * pulse * voiceEnergy).dp)
                        .graphicsLayer { rotationZ = fractalRotation }
                        .blur(20.dp)
                        .background(
                            Brush.sweepGradient(
                                listOf(Color(0xFFAA44FF), Color.Transparent, Color(0xFFAA44FF))
                            ),
                            CircleShape
                        )
                )


                // ÍRIS ----------------------------------------------------
                Box(
                    modifier = Modifier
                        .size((190 * pulse).dp)
                        .graphicsLayer { rotationZ = irisRotation }
                        .clip(RoundedCornerShape(140.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color.White,
                                    Color(0xFFB065FF),
                                    Color(0xFF2A0046)
                                )
                            )
                        )
                )


                // PUPILA ----------------------------------------------------
                Box(
                    modifier = Modifier
                        .size((90 * pulse).dp)
                        .blur(5.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color.Black, Color(0xFF180018), Color.Transparent)
                            ),
                            CircleShape
                        )
                )


                // TAP ------------------------------------------------------
                Box(
                    modifier = Modifier
                        .size((150 * pulse).dp)
                        .clickable { iniciarEscuta() }
                )
            }


            // ============================================================
            // CHAT
            // ============================================================
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF0E021A).copy(alpha = 0.85f))
                    .padding(12.dp)
            ) {

                val scroll = rememberScrollState()

                LaunchedEffect(mensagens.size) {
                    scroll.animateScrollTo(scroll.maxValue)
                }

                Column(modifier = Modifier.verticalScroll(scroll)) {
                    mensagens.forEach { msg ->
                        val align =
                            if (msg.de == "USUARIO") Alignment.CenterEnd else Alignment.CenterStart

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = align
                        ) {

                            Box(
                                modifier = Modifier
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (msg.de == "USUARIO") Color(0xFF3A1160)
                                        else Color(0xFF160B2E)
                                    )
                                    .padding(14.dp)
                            ) {
                                Text(msg.texto, color = Color(0xFFF2DBFF), fontSize = 15.sp)
                            }
                        }
                    }
                }
            }


            // ============================================================
            // BOTÃO DESLIGAR
            // ============================================================
            Button(
                onClick = {
                    tts?.speak("Desligando agora.", TextToSpeech.QUEUE_FLUSH, null, null)
                    Handler(context.mainLooper).postDelayed({
                        navController.popBackStack()
                    }, 800)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(8.dp, RoundedCornerShape(50)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF531C85))
            ) {
                Text("Desligar Calista", fontSize = 16.sp)
            }
        }
    }
}


// -------------------------------------------------------------
fun Context.sendServiceCmd(cmd: String) {
    val intent = Intent(this, CalistaWakeService::class.java)
    intent.action = cmd
    startService(intent)
}
